package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.ListingStats;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ListingStatsRepository {
    ListingStats save(ListingStats entity);
    Optional<ListingStats> findById(UUID listingId);
    List<ListingStats> findAll();
    void deleteById(UUID listingId);
    void incrementViews(UUID listingId);
    void incrementImpressions(Collection<UUID> listingIds);
}