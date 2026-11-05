package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.entity.ListingStats;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public class ListingStatsRepositoryJpaImpl extends AbstractDao<ListingStats, UUID>  implements ListingStatsRepository {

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
    public Optional<ListingStats> findById(UUID listingId) {
        return Optional.ofNullable(find(listingId));
    }

    @Override
    public List<ListingStats> findAll() {
        return super.findAll();
    }

    @Override
    public void deleteById(UUID listingId) {
        super.delete(listingId);
    }

    @Override
    public void incrementViews(UUID listingId) {
        entityManager.createQuery("""
            UPDATE ListingStats s
               SET s.views = s.views + 1, s.updatedAt = :now
             WHERE s.listingId = :id
            """)
                .setParameter("now", LocalDateTime.now())
                .setParameter("id", listingId)
                .executeUpdate();
    }

    @Override
    public void incrementImpressions(Collection<UUID> listingIds) {
        if (listingIds.isEmpty()) return;
        entityManager.createQuery("""
            UPDATE ListingStats s
               SET s.impressions = s.impressions + 1, s.updatedAt = :now
             WHERE s.listingId IN :ids
            """)
                .setParameter("now", LocalDateTime.now())
                .setParameter("ids", listingIds)
                .executeUpdate();
    }
}