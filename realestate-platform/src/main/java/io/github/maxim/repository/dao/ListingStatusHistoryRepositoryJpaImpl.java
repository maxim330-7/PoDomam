package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ListingStatusHistoryRepositoryJpaImpl extends AbstractDao<ListingStatusHistory, UUID> implements ListingStatusHistoryRepository {

    public ListingStatusHistoryRepositoryJpaImpl() { super(ListingStatusHistory.class); }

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
