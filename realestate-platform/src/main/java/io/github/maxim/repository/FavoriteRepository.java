package io.github.maxim.repository;

import io.github.maxim.entity.Favorite;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository {
    Favorite save(Favorite entity);
    Optional<Favorite> findByListingIdAndUserId(Long listingId, Long userId);
    List<Favorite> findAll();
    List<Favorite> findByUserId(Long userId);
    List<Favorite> findByListingId(Long listingId);
    void deleteByListingIdAndUserId(Long listingId, Long userId);
    void deleteById(Favorite.FavoriteId id);
    Optional<Favorite> findById(Favorite.FavoriteId id);
}