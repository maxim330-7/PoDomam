package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.CreateListingImageDto;
import io.github.maxim.dto.ListingImageDto;
import io.github.maxim.dto.UpdateListingImageDto;
import java.util.List;


public interface ListingImageService {
    ListingImageDto create(CreateListingImageDto dto);
    ListingImageDto getImage(UUID id);
    List<ListingImageDto> getImagesByListing(UUID listingId);
    ListingImageDto update(UUID id, UpdateListingImageDto dto);
    void deleteImage(UUID id);
}
