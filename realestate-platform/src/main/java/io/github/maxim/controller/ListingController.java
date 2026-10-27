package io.github.maxim.controller;

import io.github.maxim.dto.ChangeListingStatusDto;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.service.ListingService;
import io.github.maxim.security.AuthorizationService;
import io.github.maxim.service.SoftDeleteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService service;
    private final AuthorizationService authorization;
    private final SoftDeleteService softDeleteService;

    @Autowired
    public ListingController(ListingService service, AuthorizationService authorization, SoftDeleteService softDeleteService) {
        this.service = service;
        this.authorization = authorization;
        this.softDeleteService = softDeleteService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER') and @authorization.isAccountWritable(authentication.name)")
    public ListingDto create(@Valid @RequestBody CreateListingDto dto, Authentication authentication) {
        dto.setSellerId(authorization.getCurrentUserId(authentication.getName()));
        return service.create(dto);
    }

    @GetMapping
    @PreAuthorize("permitAll()")
    public List<ListingDto> readAll(Authentication authentication) {
        String viewer = authentication == null || !authentication.isAuthenticated()
                ? null : authentication.getName();
        return service.getAllListings(viewer);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.canReadListing(#p0, authentication.name)")
    public ListingDto read(@PathVariable Long id, Authentication authentication) {
        String viewer = authentication == null ? null : authentication.getName();
        return service.getListing(id, viewer);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR') or (@authorization.isListingOwner(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name))")
    public ListingDto changeStatus(@PathVariable Long id,
                                   @Valid @RequestBody ChangeListingStatusDto dto,
                                   Authentication authentication) {
        return service.changeStatus(id, dto, authentication.getName());
    }

    @GetMapping("/{id}/with-building")
    @PreAuthorize("@authorization.canReadPublicListing(#p0, authentication.name)")
    public ListingDto readWithBuilding(@PathVariable Long id, Authentication authentication) {
        String viewer = authentication == null || !authentication.isAuthenticated()
                ? null : authentication.getName();
        return service.getListingWithBuilding(id, viewer);
    }

    @GetMapping("/by-price")
    @PreAuthorize("permitAll()")
    public List<ListingDto> readByPriceRange(@RequestParam BigDecimal min, @RequestParam BigDecimal max) {
        return service.getListingsByPriceRange(min, max);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.isListingOwner(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name)")
    public ListingDto update(@PathVariable Long id, @Valid @RequestBody UpdateListingDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isListingOwner(#p0, authentication.name)")
    public String delete(@PathVariable Long id) {
        service.deleteListing(id);
        return "Deleted id = " + id;
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN') or (@authorization.isListingOwner(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name))")
    public void restore(@PathVariable Long id, Authentication authentication) {
        softDeleteService.restoreListing(id, authentication.getName());
    }
}
