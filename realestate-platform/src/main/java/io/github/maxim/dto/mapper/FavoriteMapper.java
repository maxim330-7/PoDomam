package io.github.maxim.dto.mapper;

import io.github.maxim.dto.FavoriteDto;
import io.github.maxim.entity.Favorite;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FavoriteMapper {

    default FavoriteDto toDto(Favorite entity) {
        if (entity == null) return null;
        FavoriteDto dto = new FavoriteDto();
        dto.setListingId(entity.getListingId());
        dto.setUserId(entity.getUserId());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    default Favorite toEntity(FavoriteDto dto) {
        if (dto == null) return null;
        Favorite favorite = new Favorite();
        favorite.setListingId(dto.getListingId());
        favorite.setUserId(dto.getUserId());
        return favorite;
    }
}