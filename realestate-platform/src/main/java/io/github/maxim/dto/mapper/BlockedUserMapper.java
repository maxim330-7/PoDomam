package io.github.maxim.dto.mapper;

import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.entity.BlockedUser;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BlockedUserMapper {

    default BlockedUserDto toDto(BlockedUser entity) {
        if (entity == null) return null;
        return new BlockedUserDto(
                entity.getBlockedByUserId(),
                entity.getBlockedUserId(),
                entity.getBlockingAt());
    }

    default BlockedUser toEntity(BlockedUserDto dto) {
        if (dto == null) return null;
        BlockedUser blockedUser = new BlockedUser();
        blockedUser.setBlockedByUserId(dto.getBlockedByUserId());
        blockedUser.setBlockedUserId(dto.getBlockedUserId());
        return blockedUser;
    }
}