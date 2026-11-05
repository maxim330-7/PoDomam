package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.ListingImage;

import java.util.List;
import java.util.Optional;

public interface ListingImageRepository {
    ListingImage save(ListingImage entity);
    Optional<ListingImage> findById(UUID id);
    List<ListingImage> findAll();
    List<ListingImage> findByListingId(UUID listingId);
    void deleteById(UUID id);
}