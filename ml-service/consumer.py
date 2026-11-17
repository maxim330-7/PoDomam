import json
import logging
import math
import os

import joblib
import numpy as np
import pandas as pd
import sklearn
from confluent_kafka import Consumer, Producer

from pathlib import Path

HEARTBEAT_FILE = Path("/tmp/ml-service.heartbeat")


REQUEST_TOPIC = "listing.price-estimation.requests"
REPLY_TOPIC = "listing.price-estimation.replies"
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
    request_id = request.get("requestId")
    listing_id = request.get("listingId")
    features = request.get("features")
    if not listing_id or not isinstance(features, dict):
        return make_reply(request_id, listing_id, "INVALID_REQUEST")

    if features.get("isRent") is not False or features.get("propertyType") != "APARTMENT":
        return make_reply(request_id, listing_id, "UNSUPPORTED")

    row = pd.DataFrame(
        [[features.get(name) for name in model_features]],
        columns=model_features,
    ).apply(pd.to_numeric, errors="coerce")
    if row.isna().any(axis=None):
        return make_reply(request_id, listing_id, "NOT_ENOUGH_DATA")

    predicted_value = float(bundle["model"].predict(row)[0])
    price = float(np.expm1(predicted_value) if bundle.get("log_target") else predicted_value)
    if not math.isfinite(price) or price < 0:
        return make_reply(request_id, listing_id, "MODEL_ERROR")

    return make_reply(request_id, listing_id, "OK", round(price))


def make_reply(request_id, listing_id, status, price=None):
    return {
        "requestId": request_id,
        "listingId": listing_id,
        "status": status,
        "price": price,
    }


while True:
    kafka_message = consumer.poll(1.0)
    HEARTBEAT_FILE.touch()
    if kafka_message is None:
        continue
    if kafka_message.error():
        logger.error("Kafka consumer error: %s", kafka_message.error())
        continue

    request = None
    try:
        request = json.loads(kafka_message.value())
        if not isinstance(request, dict):
            raise ValueError("request is not a JSON object")
        request_id = request.get("requestId")
        listing_id = request.get("listingId")
        if not request_id or not listing_id:
            logger.error("Request without requestId/listingId, skipping: %r", request)
            consumer.commit(message=kafka_message, asynchronous=False)
            continue
        result = estimate(request)
    except Exception:
        logger.exception("Failed to process a price estimation request")
        listing_id = request.get("listingId") if isinstance(request, dict) else None
        request_id = request.get("requestId") if isinstance(request, dict) else None
        if not request_id or not listing_id:
            consumer.commit(message=kafka_message, asynchronous=False)
            continue
        result = make_reply(request_id, listing_id, "MODEL_ERROR")

    try:
        producer.produce(
            REPLY_TOPIC,
            key=str(result.get("listingId") or ""),
            value=json.dumps(result, allow_nan=False),
        )
        pending_messages = producer.flush(10)
        if pending_messages:
            raise RuntimeError(f"{pending_messages} reply message(s) were not delivered")
        consumer.commit(message=kafka_message, asynchronous=False)
    except Exception:
        logger.exception("Failed to publish the price estimation reply")
        raise
