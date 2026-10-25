package io.github.maxim.controller;

import io.github.maxim.dto.FavoriteDto;
import io.github.maxim.service.FavoriteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService service;

    @Autowired
    public FavoriteController(FavoriteService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("@authorization.canCreateFavorite(#p0.userId, authentication.name)")
    public FavoriteDto create(@Valid  @RequestBody FavoriteDto dto) {
        return service.create(dto);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<FavoriteDto> readAll() {
        return service.getAllFavorites();
    }

    @GetMapping("/listings/{listingId}/users/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.canManageFavorite(#p0, #p1, authentication.name)")
    public FavoriteDto read(@PathVariable Long listingId, @PathVariable Long userId) {
        return service.getFavorite(listingId, userId);
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isCurrentUser(#p0, authentication.name)")
    public List<FavoriteDto> readByUser(@PathVariable Long userId) {
        return service.getFavoritesByUser(userId);
    }

    @GetMapping("/listings/{listingId}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.ownsListing(#p0, authentication.name)")
    public List<FavoriteDto> readByListing(@PathVariable Long listingId) {
        return service.getFavoritesByListing(listingId);
    }

    @DeleteMapping("/listings/{listingId}/users/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.canManageFavorite(#p0, #p1, authentication.name)")
    public String delete(@PathVariable Long listingId, @PathVariable Long userId) {
        service.deleteFavorite(listingId, userId);
        return "Deleted favorite: listingId=" + listingId + ", userId=" + userId;
    }
}
