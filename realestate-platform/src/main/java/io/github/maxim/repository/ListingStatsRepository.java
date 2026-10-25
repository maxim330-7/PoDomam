package io.github.maxim.repository;

import io.github.maxim.entity.ListingStats;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ListingStatsRepository {
    ListingStats save(ListingStats entity);
    Optional<ListingStats> findById(Long listingId);
    List<ListingStats> findAll();
    void deleteById(Long listingId);
    void incrementViews(Long listingId);
    void incrementImpressions(Collection<Long> listingIds);
}