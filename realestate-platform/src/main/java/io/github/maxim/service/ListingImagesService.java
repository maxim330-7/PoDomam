package io.github.maxim.service;

import io.github.maxim.dto.CreateListingImagesDto;
import io.github.maxim.dto.ListingImagesDto;
import io.github.maxim.dto.UpdateListingImagesDto;

import java.util.List;
import java.util.Optional;

public interface ListingImagesService {
    ListingImagesDto create(CreateListingImagesDto dto);
    Optional<ListingImagesDto> getImage(Long id);
    List<ListingImagesDto> getAllImages();
    List<ListingImagesDto> getImagesByListing(Long listingId);
    ListingImagesDto update(Long id, UpdateListingImagesDto dto);
    void deleteImage(Long id);
}