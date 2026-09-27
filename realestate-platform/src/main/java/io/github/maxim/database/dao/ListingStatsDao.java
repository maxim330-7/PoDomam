package io.github.maxim.database.dao;

import io.github.maxim.database.ListingStatsDatabase;
import io.github.maxim.entity.ListingStats;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class ListingStatsDao implements ListingStatsDatabase {
    private final Map<Long, ListingStats> statsMap = new HashMap<>();

    public ListingStatsDao() {
        ListingStats stats1 = ListingStats.builder()
                .listingId(1L)
                .impressions(150L)
                .views(20L)
                .build();
        ListingStats stats2 = ListingStats.builder()
                .listingId(2L)
                .impressions(80L)
                .views(5L)
                .build();

        save(stats1);
        save(stats2);
    }

    @Override
    public ListingStats save(ListingStats entity) {
        statsMap.put(entity.getListingId(), entity);
        return entity;
    }

    @Override
    public Optional<ListingStats> findById(Long listingId) {
        return Optional.ofNullable(statsMap.get(listingId));
    }

    @Override
    public List<ListingStats> findAll() {
        return new ArrayList<>(statsMap.values());
    }

    @Override
    public void deleteById(Long listingId) {
        statsMap.remove(listingId);
    }
}