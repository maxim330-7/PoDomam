package io.github.maxim.dto.mapping;

import io.github.maxim.dto.CreateListingImagesDto;
import io.github.maxim.dto.ListingImagesDto;
import io.github.maxim.dto.UpdateListingImagesDto;
import io.github.maxim.entity.ListingImages;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ListingImagesMapping {

    default ListingImagesDto toDto(ListingImages e) {
        if (e == null) return null;
        return ListingImagesDto.builder()
                .imageId(e.getImageId())
                .listingId(e.getListingId())
                .imageUrl(e.getImageUrl())
                .sortOrder(e.getSortOrder())
                .build();
    }

    default ListingImages toEntity(CreateListingImagesDto dto) {
        if (dto == null) return null;
        return ListingImages.builder()
                .listingId(dto.getListingId())
                .imageUrl(dto.getImageUrl())
                .sortOrder(dto.getSortOrder())
                .build();
    }

    default void updateEntityFromDto(UpdateListingImagesDto dto, ListingImages entity) {
        if (dto.getImageUrl() != null)  entity.setImageUrl(dto.getImageUrl());
        if (dto.getSortOrder() != null) entity.setSortOrder(dto.getSortOrder());
    }
}