package io.github.maxim.dto.mapping;

import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.entity.ListingStats;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ListingStatsMapping {
    ListingStatsDto toDto(ListingStats entity);
    ListingStats toEntity(ListingStatsDto dto);
}