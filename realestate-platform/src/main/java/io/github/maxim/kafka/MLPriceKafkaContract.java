package io.github.maxim.kafka;

public final class MLPriceKafkaContract {
    public static final String REQUEST_TOPIC = "listing.price-estimation.requests";
    public static final String REPLY_TOPIC = "listing.price-estimation.replies";
    public static final String CORRELATION_HEADER = "kafka_correlationId";

    private MLPriceKafkaContract() {
    }
}
