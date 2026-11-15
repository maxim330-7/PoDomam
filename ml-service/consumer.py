import json
import logging
import math
import os

import joblib
import numpy as np
import pandas as pd
import sklearn
from confluent_kafka import Consumer, Producer


REQUEST_TOPIC = "listing.price-estimation.requests"
REPLY_TOPIC = "listing.price-estimation.replies"
CORRELATION_HEADER = "kafka_correlationId"
EXPECTED_FEATURES = {
    "rooms",
    "livingArea",
    "kitchenArea",
    "floor",
    "totalFloors",
    "apartmentType",
    "region",
    "renovationCosmetic",
    "renovationEuropean",
    "renovationDesigner",
    "renovationNone",
}

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")
logger = logging.getLogger("ml-price-consumer")

bundle = joblib.load("model.joblib")
model_features = bundle.get("features")
if not isinstance(model_features, list) or set(model_features) != EXPECTED_FEATURES:
    raise RuntimeError(
        "model.joblib feature schema does not match the Java prediction request; "
        f"expected={sorted(EXPECTED_FEATURES)}, actual={model_features}"
    )

model_feature_names = getattr(bundle["model"], "feature_names_in_", None)
if model_feature_names is not None and list(model_feature_names) != model_features:
    raise RuntimeError("model.joblib feature order does not match its saved feature list")

trained_sklearn_version = bundle.get("sklearn")
if trained_sklearn_version and trained_sklearn_version != sklearn.__version__:
    logger.warning(
        "Model was trained with scikit-learn %s, runtime has %s",
        trained_sklearn_version,
        sklearn.__version__,
    )

bootstrap_servers = os.getenv("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092")
consumer = Consumer(
    {
        "bootstrap.servers": bootstrap_servers,
        "group.id": "price-estimator",
        "auto.offset.reset": "earliest",
        "enable.auto.commit": False,
    }
)
producer = Producer({"bootstrap.servers": bootstrap_servers})
consumer.subscribe([REQUEST_TOPIC])


def estimate(request):
    listing_id = request.get("listingId")
    features = request.get("features")
    if not listing_id or not isinstance(features, dict):
        return {"listingId": listing_id, "status": "INVALID_REQUEST"}

    if features.get("isRent") is not False or features.get("propertyType") != "APARTMENT":
        return {"listingId": listing_id, "status": "UNSUPPORTED"}

    row = pd.DataFrame(
        [[features.get(name) for name in model_features]],
        columns=model_features,
    ).apply(pd.to_numeric, errors="coerce")
    if row.isna().any(axis=None):
        return {"listingId": listing_id, "status": "NOT_ENOUGH_DATA"}

    predicted_value = float(bundle["model"].predict(row)[0])
    price = float(np.expm1(predicted_value) if bundle.get("log_target") else predicted_value)
    if not math.isfinite(price) or price < 0:
        return {"listingId": listing_id, "status": "MODEL_ERROR"}

    return {"listingId": listing_id, "status": "OK", "price": round(price)}


def correlation_headers(message):
    headers = message.headers() or []
    correlation_id = next(
        (value for name, value in headers if name == CORRELATION_HEADER),
        None,
    )
    if correlation_id is None:
        return None
    return [(CORRELATION_HEADER, correlation_id)]


while True:
    kafka_message = consumer.poll(1.0)
    if kafka_message is None:
        continue
    if kafka_message.error():
        logger.error("Kafka consumer error: %s", kafka_message.error())
        continue

    reply_headers = correlation_headers(kafka_message)
    if reply_headers is None:
        logger.error("Request message has no %s header", CORRELATION_HEADER)
        consumer.commit(message=kafka_message, asynchronous=False)
        continue

    request = None
    try:
        request = json.loads(kafka_message.value())
        result = estimate(request)
    except Exception:
        logger.exception("Failed to process a price estimation request")
        listing_id = request.get("listingId") if isinstance(request, dict) else None
        result = {"listingId": listing_id, "status": "MODEL_ERROR"}

    try:
        producer.produce(
            REPLY_TOPIC,
            key=str(result.get("listingId") or ""),
            value=json.dumps(result, allow_nan=False),
            headers=reply_headers,
        )
        pending_messages = producer.flush(10)
        if pending_messages:
            raise RuntimeError(f"{pending_messages} reply message(s) were not delivered")
        consumer.commit(message=kafka_message, asynchronous=False)
    except Exception:
        logger.exception("Failed to publish the price estimation reply")
        raise
