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
        dto.setListingId(e.getListing() != null ?
                e.getListing().getListingId():null);
        dto.setBuyerId(e.getBuyer() != null ?
                e.getBuyer().getUserId() : null);
        dto.setBuyer(PublicUserMapper.toDto(e.getBuyer()));
        dto.setSeller(e.getListing() != null && e.getListing().getSeller() != null
                ? PublicUserMapper.toDto(e.getListing().getSeller()) : null);
        dto.setAssignedAdminId(e.getAssignedAdmin() != null ?
                e.getAssignedAdmin().getUserId() : null);
        dto.setAssignedAgent(PublicUserMapper.toDto(e.getAssignedAdmin()));
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }

    default Dialog toEntity(CreateDialogDto dto) {
        if (dto == null) return null;
        return new Dialog();
    }
}
