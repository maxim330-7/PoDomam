package io.github.maxim.service;

import io.github.maxim.dto.CreateListingStatusHistoryDto;
import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.UpdateListingStatusHistoryDto;

import java.util.List;
import java.util.Optional;

public interface ListingStatusHistoryService {
    ListingStatusHistoryDto create(CreateListingStatusHistoryDto dto);
    Optional<ListingStatusHistoryDto> getEntry(Long id);
    List<ListingStatusHistoryDto> getAllEntries();
    ListingStatusHistoryDto update(Long id, UpdateListingStatusHistoryDto dto);
    void deleteEntry(Long id);
}