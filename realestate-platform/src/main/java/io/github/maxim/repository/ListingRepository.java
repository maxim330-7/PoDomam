package io.github.maxim.repository;

import java.util.Optional;
import java.util.UUID;

import io.github.maxim.dto.ListingFilterDto;
import io.github.maxim.entity.Listing;
import io.github.maxim.enums.PropertyType;

import java.util.List;

public interface ListingRepository {
    List<Listing> search(ListingFilterDto filter, boolean onlyPublic, int offset, int size);
    long countSearch(ListingFilterDto filter, boolean onlyPublic);
    Optional<Listing> findByIdWithBuilding(UUID id);
    List<Listing> findBySellerId(UUID sellerId, int offset, int size);
    long countBySellerId(UUID sellerId);
    int hideActiveBySeller(UUID sellerId);
    List<Listing> findModerationQueue(int offset, int size);
    long countModerationQueue();
    boolean existsByBuildingIdAndPropertyType(UUID buildingId, PropertyType propertyType);
}
