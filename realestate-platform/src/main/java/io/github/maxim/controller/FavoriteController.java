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
import org.springframework.security.core.Authentication;
import io.github.maxim.security.AuthorizationService;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService service;
    private final AuthorizationService authorization;

    @Autowired
    public FavoriteController(FavoriteService service, AuthorizationService authorization) {
        this.service = service;
        this.authorization = authorization;
    }

    @PostMapping
    @PreAuthorize("@authorization.isAccountNotDeleted(authentication.name)")
    public FavoriteDto create(@Valid @RequestBody FavoriteDto dto, Authentication authentication) {
        dto.setUserId(authorization.getCurrentUserId(authentication.getName()));
        return service.create(dto);
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("@authorization.canReadFavorites(#p0, authentication.name)")
    public List<FavoriteDto> readByUser(@PathVariable Long userId) {
        return service.getFavoritesByUser(userId);
    }

    @DeleteMapping("/listings/{listingId}/users/{userId}")
    @PreAuthorize("@authorization.canDeleteFavorite(#p1, authentication.name)")
    public String delete(@PathVariable Long listingId, @PathVariable Long userId) {
        service.deleteFavorite(listingId, userId);
        return "Deleted favorite: listingId=" + listingId + ", userId=" + userId;
    }

    @GetMapping("/listings/{listingId}/count")
    public long getFavoriteCount(@PathVariable Long listingId) {
        return service.getFavoriteCount(listingId);
    }
}
