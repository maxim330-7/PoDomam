package io.github.maxim.dto.mapper;

import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.entity.ListingStatusHistory;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ListingStatusHistoryMapper {

    default ListingStatusHistoryDto toDto(ListingStatusHistory e) {
        if (e == null) return null;
        ListingStatusHistoryDto dto = new ListingStatusHistoryDto();
        dto.setLogId(e.getLogId());
        dto.setUpdatedBy(e.getUpdatedBy() != null ?
                e.getUpdatedBy().getUserId() : null);
        dto.setListingId(e.getListing() != null ?
                e.getListing().getListingId() : null);
        dto.setOldStatus(e.getOldStatus());
        dto.setNewStatus(e.getNewStatus());
        dto.setUpdatedAt(e.getUpdatedAt());
        dto.setDescription(e.getDescription());
        return dto;
    }

}
