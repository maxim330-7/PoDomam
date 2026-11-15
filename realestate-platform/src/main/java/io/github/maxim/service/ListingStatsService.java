package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.ListingStatsDto;
import java.util.List;

public interface ListingStatsService {
    List<ListingStatsDto> getAllStats();
    Object getStatsForViewer(UUID listingId, String email);
}
