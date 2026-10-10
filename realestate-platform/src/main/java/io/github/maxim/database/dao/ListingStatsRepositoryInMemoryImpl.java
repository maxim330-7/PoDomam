package io.github.maxim.database.dao;
import io.github.maxim.database.ListingStatsRepository;
import io.github.maxim.entity.ListingStats;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ListingStatsRepositoryInMemoryImpl implements ListingStatsRepository {
    private final Map<Long, ListingStats> statsMap = new HashMap<>();

    public ListingStatsRepositoryInMemoryImpl() {
        ListingStats stats1 = new ListingStats();
        stats1.setListingId(1L);
        stats1.setImpressions(150L);
        stats1.setViews(20L);

        ListingStats stats2 = new ListingStats();
        stats2.setListingId(2L);
        stats2.setImpressions(80L);
        stats2.setViews(5L);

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