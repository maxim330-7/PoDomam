package io.github.maxim.database;

import io.github.maxim.entity.ListingStats;

import java.util.List;
import java.util.Optional;

public interface ListingStatsDatabase {
    ListingStats save(ListingStats entity);
    Optional<ListingStats> findById(Long listingId);
    List<ListingStats> findAll();
    void deleteById(Long listingId);
}