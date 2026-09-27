package io.github.maxim.service;

import io.github.maxim.dto.ListingStatsDto;

import java.util.List;
import java.util.Optional;

public interface ListingStatsService {
    ListingStatsDto create(ListingStatsDto dto);
    Optional<ListingStatsDto> getStats(Long listingId);
    List<ListingStatsDto> getAllStats();
    ListingStatsDto incrementImpressions(Long listingId);
    ListingStatsDto incrementViews(Long listingId);
    void deleteStats(Long listingId);
}