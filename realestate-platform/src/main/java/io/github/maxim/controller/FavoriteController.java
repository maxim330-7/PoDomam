package io.github.maxim.controller;

import io.github.maxim.dto.FavoriteDto;
import io.github.maxim.service.FavoriteService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final FavoriteService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public FavoriteController(FavoriteService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    @PostMapping
    public String create(@RequestBody FavoriteDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    @GetMapping
    public String readAll() {
        return jsonHelper.toJson(service.getAllFavorites());
    }

    @GetMapping("/listings/{listingId}/users/{userId}")
    public String read(@PathVariable Long listingId,@PathVariable Long userId) {
        return jsonHelper.toJson(service.getFavorite(listingId, userId));
    }

    @GetMapping("/users/{userId}")
    public String readByUser(@PathVariable Long userId) {
        return jsonHelper.toJson(service.getFavoritesByUser(userId));
    }

    @GetMapping("/listings/{listingId}")
    public String readByListing(@PathVariable Long listingId) {
        return jsonHelper.toJson(service.getFavoritesByListing(listingId));
    }

    @DeleteMapping("/listings/{listingId}/users/{userId}")
    public String delete(@PathVariable Long listingId, @PathVariable Long userId) {
        service.deleteFavorite(listingId, userId);
        return "Deleted favorite: listingId=" + listingId + ", userId=" + userId;
    }
}