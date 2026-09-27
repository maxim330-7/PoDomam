package io.github.maxim.service;

import io.github.maxim.dto.FavoritesDto;

import java.util.List;
import java.util.Optional;

public interface FavoritesService {
    FavoritesDto create(FavoritesDto dto);
    Optional<FavoritesDto> getFavorite(Long listingId, Long userId);
    List<FavoritesDto> getAllFavorites();
    List<FavoritesDto> getFavoritesByUser(Long userId);
    List<FavoritesDto> getFavoritesByListing(Long listingId);
    void deleteFavorite(Long listingId, Long userId);
}