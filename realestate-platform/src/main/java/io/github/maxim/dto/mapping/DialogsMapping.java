package io.github.maxim.dto.mapping;

import io.github.maxim.dto.CreateDialogsDto;
import io.github.maxim.dto.DialogsDto;
import io.github.maxim.dto.UpdateDialogsDto;
import io.github.maxim.entity.Dialogs;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DialogsMapping {

    default DialogsDto toDto(Dialogs e) {
        if (e == null) return null;
        return DialogsDto.builder()
                .dialogId(e.getDialogId())
                .listingId(e.getListingId())
                .buyerId(e.getBuyerId())
                .assignedAdminId(e.getAssignedAdminId())
                .createdAt(e.getCreatedAt())
                .build();
    }

    default Dialogs toEntity(CreateDialogsDto dto) {
        if (dto == null) return null;
        return Dialogs.builder()
                .listingId(dto.getListingId())
                .buyerId(dto.getBuyerId())
                .assignedAdminId(dto.getAssignedAdminId())
                .build();
    }

    default void updateEntityFromDto(UpdateDialogsDto dto, Dialogs entity) {
        if (dto.getAssignedAdminId() != null) entity.setAssignedAdminId(dto.getAssignedAdminId());
    }
}