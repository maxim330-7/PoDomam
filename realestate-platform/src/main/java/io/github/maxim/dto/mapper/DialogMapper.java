package io.github.maxim.dto.mapper;

import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.UpdateDialogDto;
import io.github.maxim.entity.Dialog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DialogMapper {

    default DialogDto toDto(Dialog e) {
        if (e == null) return null;
        DialogDto dto = new DialogDto();
        dto.setDialogId(e.getDialogId());
        dto.setListingId(e.getListingId());
        dto.setBuyerId(e.getBuyerId());
        dto.setAssignedAdminId(e.getAssignedAdminId());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }

    default Dialog toEntity(CreateDialogDto dto) {
        if (dto == null) return null;
        Dialog dialog = new Dialog();
        dialog.setListingId(dto.getListingId());
        dialog.setBuyerId(dto.getBuyerId());
        dialog.setAssignedAdminId(dto.getAssignedAdminId());
        return dialog;
    }

    default void updateEntityFromDto(UpdateDialogDto dto, Dialog entity) {
        if (dto.getAssignedAdminId() != null) entity.setAssignedAdminId(dto.getAssignedAdminId());
    }
}