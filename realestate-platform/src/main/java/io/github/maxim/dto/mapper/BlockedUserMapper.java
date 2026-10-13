package io.github.maxim.dto.mapper;

import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.entity.BlockedUser;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BlockedUserMapper {

    default BlockedUserDto toDto(BlockedUser entity) {
        if (entity == null) return null;
        Long blockedByUserId = entity.getBlockedBy() != null
                ? entity.getBlockedBy().getUserId()
                : (entity.getId() != null ? entity.getId().getBlockedByUserId() : null);
        Long blockedUserId = entity.getBlocked() != null
                ? entity.getBlocked().getUserId()
                : (entity.getId() != null ? entity.getId().getBlockedUserId() : null);
        return new BlockedUserDto(blockedByUserId, blockedUserId, entity.getBlockingAt());
    }

    default BlockedUser toEntity(BlockedUserDto dto) {
        if (dto == null) return null;
        BlockedUser blockedUser = new BlockedUser();
        blockedUser.setId(new BlockedUser.BlockedUserId(
                dto.getBlockedByUserId(),
                dto.getBlockedUserId()));
        blockedUser.setBlockingAt(dto.getBlockingAt());
        return blockedUser;
    }
}