package io.github.maxim.service;

import io.github.maxim.dto.ListingStatusHistoryDto;

import java.util.List;

public interface ListingStatusHistoryService {
    ListingStatusHistoryDto getEntry(Long id);
    List<ListingStatusHistoryDto> getAllEntries();
    List<ListingStatusHistoryDto> getByListing(Long listingId);
}