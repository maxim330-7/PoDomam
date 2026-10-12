package io.github.maxim.service;

import io.github.maxim.dto.ListingStatsDto;
import java.util.List;

public interface ListingStatsService {
    ListingStatsDto create(ListingStatsDto dto);
    ListingStatsDto getStats(Long listingId);
    List<ListingStatsDto> getAllStats();
    ListingStatsDto incrementImpressions(Long listingId);
    ListingStatsDto incrementViews(Long listingId);
    void deleteStats(Long listingId);
}