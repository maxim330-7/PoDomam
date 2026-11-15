package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.Favorite;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository {
    Optional<Favorite> findByListingIdAndUserId(UUID listingId, UUID userId);
    List<Favorite> findByUserId(UUID userId);
    void deleteByListingIdAndUserId(UUID listingId, UUID userId);
    boolean existsById(UUID listingId, String viewerEmail);
    long countByListingId(UUID listingId);
}
