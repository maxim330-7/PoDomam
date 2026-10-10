package io.github.maxim.dto.mapper;

import io.github.maxim.dto.CreateListingStatusHistoryDto;
import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.UpdateListingStatusHistoryDto;
import io.github.maxim.entity.ListingStatusHistory;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ListingStatusHistoryMapper {

    default ListingStatusHistoryDto toDto(ListingStatusHistory e) {
        if (e == null) return null;
        ListingStatusHistoryDto dto = new ListingStatusHistoryDto();
        dto.setLogId(e.getLogId());
        dto.setUpdatedBy(e.getUpdatedBy());
        dto.setListingId(e.getListingId());
        dto.setOldStatus(e.getOldStatus());
        dto.setNewStatus(e.getNewStatus());
        dto.setUpdatedAt(e.getUpdatedAt());
        dto.setDescription(e.getDescription());
        return dto;
    }

    default ListingStatusHistory toEntity(CreateListingStatusHistoryDto dto) {
        if (dto == null) return null;
        ListingStatusHistory history = new ListingStatusHistory();
        history.setUpdatedBy(dto.getUpdatedBy());
        history.setListingId(dto.getListingId());
        history.setOldStatus(dto.getOldStatus());
        history.setNewStatus(dto.getNewStatus());
        history.setDescription(dto.getDescription());
        return history;
    }

    default void updateEntityFromDto(UpdateListingStatusHistoryDto dto, ListingStatusHistory entity) {
        if (dto.getDescription() != null) entity.setDescription(dto.getDescription());
    }
}