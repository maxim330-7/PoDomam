package io.github.maxim.service;

import io.github.maxim.dto.CreateListingsDto;
import io.github.maxim.dto.ListingsDto;
import io.github.maxim.dto.UpdateListingsDto;
import io.github.maxim.enums.ListingStatusType;

import java.util.List;
import java.util.Optional;

public interface ListingsService {
    ListingsDto create(CreateListingsDto dto);
    Optional<ListingsDto> getListing(Long id);
    List<ListingsDto> getAllListings();
    ListingsDto update(Long id, UpdateListingsDto dto);
    void deleteListing(Long id);
    ListingsDto changeStatus(Long id, ListingStatusType status, Long performedBy);
}