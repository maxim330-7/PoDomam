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
    public FavoriteDto create(@Valid  @RequestBody FavoriteDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<FavoriteDto> readAll() {
        return service.getAllFavorites();
    }

    @GetMapping("/users/{userId}")
    public List<FavoriteDto> readByUser(@PathVariable Long userId) {
        return service.getFavoritesByUser(userId);
    }

    @GetMapping("/listings/{listingId}")
    public List<FavoriteDto> readByListing(@PathVariable Long listingId) {
        return service.getFavoritesByListing(listingId);
    }

    @DeleteMapping("/listings/{listingId}/users/{userId}")
    public String delete(@PathVariable Long listingId, @PathVariable Long userId) {
        service.deleteFavorite(listingId, userId);
        return "Deleted favorite: listingId=" + listingId + ", userId=" + userId;
    }

    @GetMapping("/listings/{listingId}/count")
    public long getFavoriteCount(@PathVariable Long listingId) {
        return service.getFavoriteCount(listingId);
    }
}
