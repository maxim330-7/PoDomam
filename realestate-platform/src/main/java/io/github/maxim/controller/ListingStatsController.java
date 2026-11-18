package io.github.maxim.controller;

import java.util.UUID;

import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.service.ListingStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
    public List<ListingStatsDto> readAll() {
        return service.getAllStats();
    }

    @GetMapping("/{listingId}")
    @PreAuthorize("@authorization.canReadListing(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name)")
    public ResponseEntity<?> read(@PathVariable UUID listingId, Authentication authentication) {
        String email = authentication == null ? null : authentication.getName();

        Object result = service.getStatsForViewer(listingId, email);
        return ResponseEntity.ok(result);
    }


}