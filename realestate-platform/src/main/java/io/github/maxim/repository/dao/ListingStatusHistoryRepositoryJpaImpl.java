package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.AbstractDao;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ListingStatusHistoryRepositoryJpaImpl
        extends AbstractDao<ListingStatusHistory, UUID>
        implements ListingStatusHistoryRepository {

    public ListingStatusHistoryRepositoryJpaImpl() {
        super(ListingStatusHistory.class);
    }

    @Override
    public ListingStatusHistory save(ListingStatusHistory entity) {
        if (entity.getLogId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public Optional<ListingStatusHistory> findById(UUID id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<ListingStatusHistory> findAll() {
        return super.findAll();
    }

    @Override
    public List<ListingStatusHistory> findByListingId(UUID listingId) {
        return entityManager.createQuery("""
                        SELECT h FROM ListingStatusHistory h
                         WHERE h.listing.listingId = :listingId
                         ORDER BY h.updatedAt DESC, h.logId DESC
                        """, ListingStatusHistory.class)
                .setParameter("listingId", listingId)
                .getResultList();
    }
}