package io.github.maxim.service;

import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.enums.ListingStatusType;

import java.util.List;
import java.util.Optional;

public interface ListingService {
    ListingDto create(CreateListingDto dto);
    ListingDto getListing(Long id);
    List<ListingDto> getAllListings();
    ListingDto update(Long id, UpdateListingDto dto);
    void deleteListing(Long id);
    ListingDto changeStatus(Long id, ListingStatusType status);
}