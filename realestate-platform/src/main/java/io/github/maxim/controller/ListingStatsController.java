package io.github.maxim.controller;

import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.service.ListingStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class ListingStatsController {

    private final ListingStatsService service;

    @Autowired
    public ListingStatsController(ListingStatsService service) {
        this.service = service;
    }

    @PostMapping
    public ListingStatsDto create(@RequestBody ListingStatsDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<ListingStatsDto> readAll() {
        return service.getAllStats();
    }

    @GetMapping("/{listingId}")
    public ListingStatsDto read(@PathVariable Long listingId) {
        return service.getStats(listingId);
    }

    @PutMapping("/{listingId}/impressions")
    public ListingStatsDto incrementImpressions(@PathVariable Long listingId) {
        return service.incrementImpressions(listingId);
    }

    @PutMapping("/{listingId}/views")
    public ListingStatsDto incrementViews(@PathVariable Long listingId) {
        return service.incrementViews(listingId);
    }

    @DeleteMapping("/{listingId}")
    public String delete(@PathVariable Long listingId) {
        service.deleteStats(listingId);
        return "Deleted id = " + listingId;
    }
}