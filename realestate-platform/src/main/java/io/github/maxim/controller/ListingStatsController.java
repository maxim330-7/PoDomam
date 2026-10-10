package io.github.maxim.controller;

import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.service.ListingStatsService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class ListingStatsController {
    private final ListingStatsService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public ListingStatsController(ListingStatsService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(ListingStatsDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        ListingStatsDto dto = jsonHelper.fromJson(json, ListingStatsDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllStats());
    }

    public String read(Long listingId) {
        return jsonHelper.toJson(service.getStats(listingId));
    }

    public String incrementImpressions(Long listingId) {
        return jsonHelper.toJson(service.incrementImpressions(listingId));
    }

    public String incrementViews(Long listingId) {
        return jsonHelper.toJson(service.incrementViews(listingId));
    }

    public String delete(Long listingId) {
        service.deleteStats(listingId);
        return "Deleted id = " + listingId;
    }
}