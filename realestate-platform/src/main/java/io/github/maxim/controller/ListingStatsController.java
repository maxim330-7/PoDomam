package io.github.maxim.controller;

import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.service.ListingStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class ListingStatsController {

    private final ListingStatsService service;

    @Autowired
    public ListingStatsController(ListingStatsService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    // Доступ: только ADMIN.
    public List<ListingStatsDto> readAll() {
        return service.getAllStats();
    }

    @GetMapping("/{listingId}")
    @PreAuthorize("@authorization.canReadListingStats(#p0, authentication.name)")
    // Доступ: ADMIN или владелец объявления.
    public ListingStatsDto read(@PathVariable Long listingId) {
        return service.getStats(listingId);
    }

    @GetMapping("/{listingId}/ctr")
    @PreAuthorize("@authorization.canReadListingStats(#p0, authentication.name)")
    // Доступ: ADMIN или владелец объявления.
    public double getCTR(@PathVariable Long listingId){
        return service.getCTR(listingId);
    }

    @GetMapping("/{listingId}/views")
    @PreAuthorize("@authorization.canReadPublicListing(#p0, authentication.name)")
    // Доступ: любой пользователь для публичного объявления; ADMIN и MODERATOR для любого.
    public double getViews(@PathVariable Long listingId){
        return service.getViews(listingId);
    }

    @GetMapping("/{listingId}/responses")
    @PreAuthorize("@authorization.canReadListingStats(#p0, authentication.name)")
    // Доступ: ADMIN или владелец объявления.
    public long getResponses(@PathVariable Long listingId) {
        return service.getResponses(listingId);
    }
}
