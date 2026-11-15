package io.github.maxim.repository;

import java.util.Optional;
import java.util.UUID;

import io.github.maxim.entity.Listing;

import java.math.BigDecimal;
import java.util.List;

public interface ListingRepository {
    List<Listing> search(BigDecimal minPrice, BigDecimal maxPrice, boolean onlyPublic, int offset, int size);
    long countSearch(BigDecimal minPrice, BigDecimal maxPrice, boolean onlyPublic);
    Optional<Listing> findByIdWithBuilding(UUID id);
    List<Listing> findBySellerId(UUID sellerId, int offset, int size);
    long countBySellerId(UUID sellerId);
    int hideActiveBySeller(UUID sellerId);
    List<Listing> findModerationQueue(int offset, int size);
    long countModerationQueue();
}
