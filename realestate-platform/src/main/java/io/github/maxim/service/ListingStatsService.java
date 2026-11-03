package io.github.maxim.service;

import io.github.maxim.dto.ListingStatsDto;
import java.util.List;

public interface ListingStatsService {
    List<ListingStatsDto> getAllStats();
    Object getStatsForViewer(Long listingId, String email);
}
