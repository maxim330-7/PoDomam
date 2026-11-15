package io.github.maxim.controller;

import java.util.UUID;

import io.github.maxim.dto.FavoriteDto;
import io.github.maxim.service.FavoriteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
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
    @ResponseStatus(HttpStatus.CREATED)
    public FavoriteDto create(@Valid @RequestBody FavoriteDto dto, Authentication authentication) {
        dto.setUserId(authorization.getCurrentUserId(authentication.getName()));
        return service.create(dto);
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("@authorization.canReadFavorites(#p0, authentication.name)")
    public List<FavoriteDto> readByUser(@PathVariable UUID userId) {
        return service.getFavoritesByUser(userId);
    }

    @DeleteMapping("/listings/{listingId}")
    @PreAuthorize("@authorization.isAccountNotDeleted(authentication.name)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID listingId, Authentication authentication) {
        UUID userId = authorization.getCurrentUserId(authentication.getName());
        service.deleteFavorite(listingId, userId);
    }
}
