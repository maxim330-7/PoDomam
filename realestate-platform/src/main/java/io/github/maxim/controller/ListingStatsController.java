package io.github.maxim.controller;

import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.service.ListingStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.NoSuchElementException;

@Component
public class ListingStatsController {
    private final ListingStatsService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public ListingStatsController(ListingStatsService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(ListingStatsDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        ListingStatsDto dto = objectMapper.readValue(json, ListingStatsDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllStats());
    }

    public String read(Long listingId) {
        return objectMapper.writeValueAsString(service.getStats(listingId)
                .orElseThrow(() -> new NoSuchElementException("Stats not found: listingId=" + listingId)));
    }

    public String incrementImpressions(Long listingId) {
        return objectMapper.writeValueAsString(service.incrementImpressions(listingId));
    }

    public String incrementViews(Long listingId) {
        return objectMapper.writeValueAsString(service.incrementViews(listingId));
    }

    public String delete(Long listingId) {
        service.deleteStats(listingId);
        return "Deleted id = " + listingId;
    }
}