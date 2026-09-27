package io.github.maxim.controller;

import io.github.maxim.dto.FavoritesDto;
import io.github.maxim.service.FavoritesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.NoSuchElementException;

@Component
public class FavoritesController {
    private final FavoritesService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public FavoritesController(FavoritesService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(FavoritesDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        FavoritesDto dto = objectMapper.readValue(json, FavoritesDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllFavorites());
    }

    public String read(Long listingId, Long userId) {
        return objectMapper.writeValueAsString(service.getFavorite(listingId, userId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Favorite not found: listingId=" + listingId + ", userId=" + userId)));
    }

    public String readByUser(Long userId) {
        return objectMapper.writeValueAsString(service.getFavoritesByUser(userId));
    }

    public String readByListing(Long listingId) {
        return objectMapper.writeValueAsString(service.getFavoritesByListing(listingId));
    }

    public String delete(Long listingId, Long userId) {
        service.deleteFavorite(listingId, userId);
        return "Deleted favorite: listingId=" + listingId + ", userId=" + userId;
    }
}