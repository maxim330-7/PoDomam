package io.github.maxim.service;

import io.github.maxim.dto.FavoriteDto;

import java.util.List;
import java.util.Optional;

public interface FavoriteService {
    FavoriteDto create(FavoriteDto dto);
    FavoriteDto getFavorite(Long listingId, Long userId);
    List<FavoriteDto> getAllFavorites();
    List<FavoriteDto> getFavoritesByUser(Long userId);
    List<FavoriteDto> getFavoritesByListing(Long listingId);
    void deleteFavorite(Long listingId, Long userId);
}