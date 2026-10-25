package io.github.maxim.controller;

import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.service.ListingStatsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
    public List<ListingStatsDto> readAll() {
        return service.getAllStats();
    }

    @GetMapping("/{listingId}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.ownsListing(#p0, authentication.name)")
    public ListingStatsDto read(@PathVariable Long listingId) {
        return service.getStats(listingId);
    }
}
