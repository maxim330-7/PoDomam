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
    @PreAuthorize("isAuthenticated() and @authorization.isAccountWritable(authentication.name)")
    //Владелец аккаунта, если он не заблокирован; продавец определяется по Authentication
    public ListingDto create(@Valid @RequestBody CreateListingDto dto, Authentication authentication) {
        dto.setSellerId(authorization.getCurrentUserId(authentication.getName()));
        return service.create(dto);
    }

    @GetMapping
    @PreAuthorize("permitAll()")
    //все
    public List<ListingDto> readAll(Authentication authentication) {
        String viewer = authentication == null || !authentication.isAuthenticated()
                ? null : authentication.getName();
        return service.getAllListings(viewer);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.canReadListing(#p0, authentication.name)")
    //`ADMIN`/`MODERATOR` получают все объявления, включая скрытые и удалённые; остальные — только `ACTIVE`. Для публичного списка засчитываются показы
    public ListingDto read(@PathVariable Long id, Authentication authentication) {
        String viewer = authentication == null ? null : authentication.getName();
        return service.getListing(id, viewer);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR') or (@authorization.isListingOwner(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name))")
    //ADMIN, MODERATOR или владелец объявления
    public ListingDto changeStatus(@PathVariable Long id,
                                   @Valid @RequestBody ChangeListingStatusDto dto,
                                   Authentication authentication) {
        return service.changeStatus(id, dto, authentication.getName());
    }

    @GetMapping("/{id}/with-building")
    @PreAuthorize("@authorization.canReadListing(#p0, authentication.name)")
    //Все для ACTIVE; владелец — своё в любом статусе; ADMIN/MODERATOR — любой статус.
    public ListingDto readWithBuilding(@PathVariable Long id, Authentication authentication) {
        String viewer = authentication == null || !authentication.isAuthenticated()
                ? null : authentication.getName();
        return service.getListingWithBuilding(id, viewer);
    }

    @GetMapping("/by-price")
    @PreAuthorize("permitAll()")
    //Все; только объявления со статусом `ACTIVE`
    public List<ListingDto> readByPriceRange(@RequestParam BigDecimal min, @RequestParam BigDecimal max) {
        return service.getListingsByPriceRange(min, max);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.isListingOwner(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name)")
    //Владелец, если его аккаунт не заблокирован
    public ListingDto update(@PathVariable Long id, @Valid @RequestBody UpdateListingDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isListingOwner(#p0, authentication.name)")
    //ADMIN или владелец объявления.
    public String delete(@PathVariable Long id) {
        service.deleteListing(id);
        return "Deleted id = " + id;
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN') or (@authorization.isListingOwner(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name))")
    //ADMIN или владелец с незаблокированным аккаунтом, пока не истёк срок хранения
    public void restore(@PathVariable Long id, Authentication authentication) {
        softDeleteService.restoreListing(id, authentication.getName());
    }
}
