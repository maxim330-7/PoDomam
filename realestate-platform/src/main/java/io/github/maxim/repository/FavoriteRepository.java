package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.Favorite;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository {
    Favorite save(Favorite entity);
    Optional<Favorite> findByListingIdAndUserId(UUID listingId, UUID userId);
    List<Favorite> findAll();
    List<Favorite> findByUserId(UUID userId);
    void deleteByListingIdAndUserId(UUID listingId, UUID userId);
    boolean existsById(UUID listingId, String viewerEmail);
    void deleteById(Favorite.FavoriteId id);
    long countByListingId(UUID listingId);
}
