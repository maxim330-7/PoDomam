package io.github.maxim.dto.mapping;

import io.github.maxim.dto.CreateListingStatusHistoryDto;
import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.UpdateListingStatusHistoryDto;
import io.github.maxim.entity.ListingStatusHistory;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ListingStatusHistoryMapping {

    default ListingStatusHistoryDto toDto(ListingStatusHistory e) {
        if (e == null) return null;
        return ListingStatusHistoryDto.builder()
                .logId(e.getLogId())
                .updatedBy(e.getUpdatedBy())
                .listingId(e.getListingId())
                .oldStatus(e.getOldStatus())
                .newStatus(e.getNewStatus())
                .updatedAt(e.getUpdatedAt())
                .description(e.getDescription())
                .build();
    }

    default ListingStatusHistory toEntity(CreateListingStatusHistoryDto dto) {
        if (dto == null) return null;
        return ListingStatusHistory.builder()
                .updatedBy(dto.getUpdatedBy())
                .listingId(dto.getListingId())
                .oldStatus(dto.getOldStatus())
                .newStatus(dto.getNewStatus())
                .description(dto.getDescription())
                .build();
    }

    default void updateEntityFromDto(UpdateListingStatusHistoryDto dto, ListingStatusHistory entity) {
        if (dto.getDescription() != null) entity.setDescription(dto.getDescription());
    }
}