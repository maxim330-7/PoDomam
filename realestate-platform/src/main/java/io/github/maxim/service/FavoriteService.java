package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.FavoriteDto;
import java.util.List;


public interface FavoriteService {
    FavoriteDto create(FavoriteDto dto);
    List<FavoriteDto> getAllFavorites();
    List<FavoriteDto> getFavoritesByUser(UUID userId);
    void deleteFavorite(UUID listingId, UUID userId);
}
