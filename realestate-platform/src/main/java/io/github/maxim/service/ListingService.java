package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.ChangeListingStatusDto;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;

import java.math.BigDecimal;
import java.util.List;
import io.github.maxim.dto.PageResponse;

public interface ListingService {
    ListingDto create(CreateListingDto dto);
    ListingDto getListing(UUID id, String viewerEmail, boolean withBuildings);
    PageResponse<ListingDto> getAllListings(String viewerEmail, BigDecimal minPrice, BigDecimal maxPrice, int page, int size);
    PageResponse<ListingDto> getListingsByOwner(UUID ownerId, int page, int size);
    ListingDto update(UUID id, UpdateListingDto dto);
    void deleteListing(UUID id);
    ListingDto changeStatus(UUID id, ChangeListingStatusDto dto, String actorEmail);
    List<ListingDto> getListingsByPriceRange(BigDecimal min, BigDecimal max);
}
