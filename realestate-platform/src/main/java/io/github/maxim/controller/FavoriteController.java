package io.github.maxim.controller;

import io.github.maxim.dto.FavoriteDto;
import io.github.maxim.service.FavoriteService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class FavoriteController {
    private final FavoriteService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public FavoriteController(FavoriteService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(FavoriteDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        FavoriteDto dto = jsonHelper.fromJson(json, FavoriteDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllFavorites());
    }

    public String read(Long listingId, Long userId) {
        return jsonHelper.toJson(service.getFavorite(listingId, userId));
    }

    public String readByUser(Long userId) {
        return jsonHelper.toJson(service.getFavoritesByUser(userId));
    }

    public String readByListing(Long listingId) {
        return jsonHelper.toJson(service.getFavoritesByListing(listingId));
    }

    public String delete(Long listingId, Long userId) {
        service.deleteFavorite(listingId, userId);
        return "Deleted favorite: listingId=" + listingId + ", userId=" + userId;
    }
}