package io.github.maxim.dto.mapper;

import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.entity.ListingStats;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ListingStatsMapper {
    ListingStatsDto toDto(ListingStats entity);
    @Mapping(target = "listing", ignore = true)
    @Mapping(target = "listingId", ignore = true)
    ListingStats toEntity(ListingStatsDto dto);
}