package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.ListingImage;

import java.util.List;

public interface ListingImageRepository {
    List<ListingImage> findByListingId(UUID listingId);
}
