package io.github.maxim.database.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.database.ListingStatsRepository;
import io.github.maxim.entity.ListingStats;
import org.springframework.stereotype.Repository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ListingStatsRepositoryJpaImpl extends AbstractDao<ListingStats, Long>  implements ListingStatsRepository {
    private final Map<Long, ListingStats> statsMap = new HashMap<>();

    public ListingStatsRepositoryJpaImpl() {
        super(ListingStats.class);
    }

    @Override
    public ListingStats save(ListingStats entity) {
        if (entity.getListingId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public Optional<ListingStats> findById(Long listingId) {
        return Optional.ofNullable(find(listingId));
    }

    @Override
    public List<ListingStats> findAll() {
        return super.findAll();
    }

    @Override
    public void deleteById(Long listingId) {
        super.delete(listingId);
    }
}