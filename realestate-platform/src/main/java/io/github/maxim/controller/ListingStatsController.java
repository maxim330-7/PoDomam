package io.github.maxim.controller;

import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.service.ListingStatsService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class ListingStatsController {
    private final ListingStatsService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public ListingStatsController(ListingStatsService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    @PostMapping
    public String create(@RequestBody ListingStatsDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    @GetMapping
    public String readAll() {
        return jsonHelper.toJson(service.getAllStats());
    }

    @GetMapping("/{listingId}")
    public String read(@PathVariable Long listingId) {
        return jsonHelper.toJson(service.getStats(listingId));
    }

    @PutMapping("/{listingId}/impressions")
    public String incrementImpressions(Long listingId) {
        return jsonHelper.toJson(service.incrementImpressions(listingId));
    }

    @PutMapping("/{listingId}/views")
    public String incrementViews(Long listingId) {
        return jsonHelper.toJson(service.incrementViews(listingId));
    }

    @DeleteMapping("/{listingId}")
    public String delete(Long listingId) {
        service.deleteStats(listingId);
        return "Deleted id = " + listingId;
    }
}