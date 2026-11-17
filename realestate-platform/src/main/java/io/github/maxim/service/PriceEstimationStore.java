package io.github.maxim.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
public class PriceEstimationStore {
    public enum Status { PENDING, READY, FAILED }

    public record Entry(UUID requestId, Status status, BigDecimal price, String errorCode, Instant updatedAt) { }

    private final Cache<UUID, Entry> cache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(10))
            .maximumSize(10_000)
            .build();

    public void putPending(UUID listingId, UUID requestId) {
        cache.put(listingId, new Entry(requestId, Status.PENDING, null, null, Instant.now()));
    }

    public Optional<Entry> get(UUID listingId) {
        return Optional.ofNullable(cache.getIfPresent(listingId));
    }

    public void complete(UUID listingId, UUID requestId, Status status, BigDecimal price, String errorCode) {
        cache.asMap().computeIfPresent(listingId, (id, current) -> current.requestId().equals(requestId)
                ? new Entry(requestId, status, price, errorCode, Instant.now())
                : current);
    }
}
