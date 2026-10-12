package io.github.maxim.service;

import io.github.maxim.dto.CreateListingStatusHistoryDto;
import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.UpdateListingStatusHistoryDto;
import java.util.List;


public interface ListingStatusHistoryService {
    ListingStatusHistoryDto create(CreateListingStatusHistoryDto dto);
    ListingStatusHistoryDto getEntry(Long id);
    List<ListingStatusHistoryDto> getAllEntries();
    ListingStatusHistoryDto update(Long id, UpdateListingStatusHistoryDto dto);
    void deleteEntry(Long id);
}