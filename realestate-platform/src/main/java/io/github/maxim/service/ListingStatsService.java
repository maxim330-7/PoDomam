package io.github.maxim.service;

import io.github.maxim.dto.ListingStatsDto;
import java.util.List;

public interface ListingStatsService {
    ListingStatsDto getStats(Long listingId);
    List<ListingStatsDto> getAllStats();
    double getCTR(Long listingId);
    Long getViews(Long listingId);
    long getResponses(Long listingId);
}
