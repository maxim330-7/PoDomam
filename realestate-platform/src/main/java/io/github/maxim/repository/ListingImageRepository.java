package io.github.maxim.repository;

import io.github.maxim.entity.ListingImage;

import java.util.List;
import java.util.Optional;

public interface ListingImageRepository {
    ListingImage save(ListingImage entity);
    Optional<ListingImage> findById(Long id);
    List<ListingImage> findAll();
    List<ListingImage> findByListingId(Long listingId);
    void deleteById(Long id);
}