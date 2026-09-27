package io.github.maxim.database;

import io.github.maxim.entity.ListingImages;

import java.util.List;
import java.util.Optional;

public interface ListingImagesDatabase {
    ListingImages save(ListingImages entity);
    Optional<ListingImages> findById(Long id);
    List<ListingImages> findAll();
    List<ListingImages> findByListingId(Long listingId);
    void deleteById(Long id);
}