package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.ListingStatusHistory;

import java.util.List;

public interface ListingStatusHistoryRepository {
    List<ListingStatusHistory> findByListingId(UUID listingId);
}
