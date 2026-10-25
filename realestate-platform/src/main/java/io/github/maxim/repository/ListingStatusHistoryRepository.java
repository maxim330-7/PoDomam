package io.github.maxim.repository;

import io.github.maxim.entity.ListingStatusHistory;

import java.util.List;
import java.util.Optional;

public interface ListingStatusHistoryRepository {
    ListingStatusHistory save(ListingStatusHistory entity);
    Optional<ListingStatusHistory> findById(Long id);
    List<ListingStatusHistory> findAll();
    List<ListingStatusHistory> findByListingId(Long listingId);
}