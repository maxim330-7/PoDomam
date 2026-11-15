package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.ListingStatusHistoryDto;

import java.util.List;

public interface ListingStatusHistoryService {
    ListingStatusHistoryDto getEntry(UUID id);
    List<ListingStatusHistoryDto> getAllEntries();
    List<ListingStatusHistoryDto> getByListing(UUID listingId);
}