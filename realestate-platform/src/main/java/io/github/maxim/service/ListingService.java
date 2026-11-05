package io.github.maxim.service;

import io.github.maxim.dto.ChangeListingStatusDto;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;

import java.math.BigDecimal;
import java.util.List;

public interface ListingService {
    ListingDto create(CreateListingDto dto);
    ListingDto getListing(Long id, String viewerEmail, boolean withBuildings);
    List<ListingDto> getAllListings(String viewerEmail, BigDecimal minPrice, BigDecimal maxPrice);
    List<ListingDto> getListingsByOwner(Long ownerId);
    ListingDto update(Long id, UpdateListingDto dto);
    void deleteListing(Long id);
    ListingDto changeStatus(Long id, ChangeListingStatusDto dto, String actorEmail);
    List<ListingDto> getListingsByPriceRange(BigDecimal min, BigDecimal max);
}
