package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingStatusHistoryDto;
import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.UpdateListingStatusHistoryDto;
import io.github.maxim.service.ListingStatusHistoryService;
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
@RequestMapping("/api/status-history")
public class ListingStatusHistoryController {

    private final ListingStatusHistoryService service;

    @Autowired
    public ListingStatusHistoryController(ListingStatusHistoryService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR') and @authorization.isCurrentUser(#p0.updatedBy, authentication.name)")
    public ListingStatusHistoryDto create(@Valid @RequestBody CreateListingStatusHistoryDto dto) {
        return service.create(dto);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public List<ListingStatusHistoryDto> readAll() {
        return service.getAllEntries();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ListingStatusHistoryDto read(@PathVariable Long id) {
        return service.getEntry(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ListingStatusHistoryDto update(@PathVariable Long id, @Valid @RequestBody UpdateListingStatusHistoryDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public String delete(@PathVariable Long id) {
        service.deleteEntry(id);
        return "Deleted id = " + id;
    }
}
