package io.github.maxim.repository;

import java.util.UUID;

import java.util.Collection;

public interface ListingStatsRepository {
    void incrementViews(UUID listingId);
    void incrementImpressions(Collection<UUID> listingIds);
}
