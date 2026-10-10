package io.github.maxim.service;

import io.github.maxim.dto.CreateListingImageDto;
import io.github.maxim.dto.ListingImageDto;
import io.github.maxim.dto.UpdateListingImageDto;

import java.util.List;
import java.util.Optional;

public interface ListingImageService {
    ListingImageDto create(CreateListingImageDto dto);
    ListingImageDto getImage(Long id);
    List<ListingImageDto> getAllImages();
    List<ListingImageDto> getImagesByListing(Long listingId);
    ListingImageDto update(Long id, UpdateListingImageDto dto);
    void deleteImage(Long id);
}