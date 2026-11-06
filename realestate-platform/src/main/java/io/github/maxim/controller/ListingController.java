package io.github.maxim.controller;

import java.util.UUID;

import io.github.maxim.dto.ChangeListingStatusDto;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.service.ListingService;
import io.github.maxim.security.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import java.math.BigDecimal;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.util.Pagination;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService service;
    private final AuthorizationService authorization;

    @Autowired
    public ListingController(ListingService service, AuthorizationService authorization) {
        this.service = service;
        this.authorization = authorization;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated() and @authorization.isAccountWritable(authentication.name)")
    @ResponseStatus(HttpStatus.CREATED)
    public ListingDto create(@Valid @RequestBody CreateListingDto dto, Authentication authentication) {
        dto.setSellerId(authorization.getCurrentUserId(authentication.getName()));
        return service.create(dto);
    }

    @GetMapping
    @PreAuthorize("permitAll()")
    public PageResponse<ListingDto> getAll(@RequestParam(required = false) BigDecimal minPrice,
                                    @RequestParam(required = false) BigDecimal maxPrice,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "20") int size,
                                    Authentication authentication) {
        String viewer = authentication == null || !authentication.isAuthenticated()
                ? null : authentication.getName();
        return service.getAllListings(viewer, minPrice, maxPrice, Pagination.validatePage(page), Pagination.validateSize(size));
    }

    @GetMapping("/owner/{ownerId}")
    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name)")
    public PageResponse<ListingDto> getByOwner(@PathVariable UUID ownerId,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        return service.getListingsByOwner(ownerId, Pagination.validatePage(page), Pagination.validateSize(size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.canReadListing(#p0, authentication.name)")
    public ListingDto read(
            @PathVariable UUID id,
            @RequestParam(required = false, defaultValue = "false") boolean withBuildings,
            Authentication authentication) {
        String viewer = authentication == null ? null : authentication.getName();
        return service.getListing(id, viewer, withBuildings);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR') or (@authorization.isListingOwner(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name))")
    public ListingDto changeStatus(@PathVariable UUID id,
                                   @Valid @RequestBody ChangeListingStatusDto dto,
                                   Authentication authentication) {
        return service.changeStatus(id, dto, authentication.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.isListingOwner(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name)")
    public ListingDto update(@PathVariable UUID id,
                             @Valid @RequestBody UpdateListingDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isListingOwner(#p0, authentication.name)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, Authentication authentication) {
        service.deleteListing(id, authorization.getCurrentUserId(authentication.getName()));
    }

}
