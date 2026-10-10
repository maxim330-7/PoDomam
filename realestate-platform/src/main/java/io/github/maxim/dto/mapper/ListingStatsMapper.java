package io.github.maxim.dto.mapper;

import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.entity.ListingStats;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ListingStatsMapper {
    ListingStatsDto toDto(ListingStats entity);
    ListingStats toEntity(ListingStatsDto dto);
}