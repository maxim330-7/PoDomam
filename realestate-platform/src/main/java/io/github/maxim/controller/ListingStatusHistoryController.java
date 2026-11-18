package io.github.maxim.controller;

import java.util.UUID;

import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.service.ListingStatusHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/status-history")
public class ListingStatusHistoryController {

    private final ListingStatusHistoryService service;

    @Autowired
    public ListingStatusHistoryController(ListingStatusHistoryService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR') and @authorization.isAccountWritable(authentication.name)")
    public List<ListingStatusHistoryDto> readAll() {
        return service.getAllEntries();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.canReadStatusHistoryEntry(#p0, authentication.name)")
    public ListingStatusHistoryDto read(@PathVariable UUID id) {
        return service.getEntry(id);
    }

    @GetMapping("/listings/{listingId}")
    @PreAuthorize("@authorization.canReadListingStatusHistory(#p0, authentication.name)")
    public List<ListingStatusHistoryDto> readByListing(@PathVariable UUID listingId) {
        return service.getByListing(listingId);
    }
}
