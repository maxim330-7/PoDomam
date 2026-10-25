package io.github.maxim.service;

import io.github.maxim.dto.FavoriteDto;
import java.util.List;


public interface FavoriteService {
    FavoriteDto create(FavoriteDto dto);
    List<FavoriteDto> getAllFavorites();
    List<FavoriteDto> getFavoritesByUser(Long userId);
    List<FavoriteDto> getFavoritesByListing(Long listingId);
    void deleteFavorite(Long listingId, Long userId);
    long getFavoriteCount(Long listingId);
}