package io.github.maxim.dto.mapping;

import io.github.maxim.dto.FavoritesDto;
import io.github.maxim.entity.Favorites;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FavoritesMapping {

    default FavoritesDto toDto(Favorites entity) {
        if (entity == null) return null;
        return FavoritesDto.builder()
                .listingId(entity.getListingId())
                .userId(entity.getUserId())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    default Favorites toEntity(FavoritesDto dto) {
        if (dto == null) return null;
        return Favorites.builder()
                .listingId(dto.getListingId())
                .userId(dto.getUserId())
                .build();
    }
}