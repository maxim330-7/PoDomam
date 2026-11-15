package io.github.maxim.dto.mapper;

import io.github.maxim.dto.CreateListingImageDto;
import io.github.maxim.dto.ListingImageDto;
import io.github.maxim.dto.UpdateListingImageDto;
import io.github.maxim.entity.ListingImage;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ListingImageMapper {

    default ListingImageDto toDto(ListingImage e) {
        if (e == null) return null;
        ListingImageDto dto = new ListingImageDto();
        dto.setImageId(e.getImageId());
        dto.setListingId(e.getListing() != null ?
                e.getListing().getListingId() : null);
        dto.setImageUrl(e.getImageUrl());
        dto.setSortOrder(e.getSortOrder());
        return dto;
    }

    default ListingImage toEntity(CreateListingImageDto dto) {
        if (dto == null) return null;
        ListingImage image = new ListingImage();
        image.setImageUrl(dto.getImageUrl());
        image.setSortOrder(dto.getSortOrder());
        return image;
    }

    default void updateEntityFromDto(UpdateListingImageDto dto, ListingImage entity) {
        if (dto.getImageUrl() != null)  entity.setImageUrl(dto.getImageUrl());
        if (dto.getSortOrder() != null) entity.setSortOrder(dto.getSortOrder());
    }
}