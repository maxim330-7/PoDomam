package io.github.maxim.database;

import io.github.maxim.entity.Favorites;

import java.util.List;
import java.util.Optional;

public interface FavoritesDatabase {
    Favorites save(Favorites entity);
    Optional<Favorites> findByListingIdAndUserId(Long listingId, Long userId);
    List<Favorites> findAll();
    List<Favorites> findByUserId(Long userId);
    List<Favorites> findByListingId(Long listingId);
    void deleteByListingIdAndUserId(Long listingId, Long userId);
}