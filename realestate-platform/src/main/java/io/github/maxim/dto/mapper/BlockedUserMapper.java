package io.github.maxim.dto.mapper;

import java.util.UUID;

import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.entity.BlockedUser;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BlockedUserMapper {

    default BlockedUserDto toDto(BlockedUser entity) {
        if (entity == null) return null;
        UUID blockedUserId = entity.getBlocked() != null
                ? entity.getBlocked().getUserId()
                : (entity.getId() != null ? entity.getId().getBlockedUserId() : null);
        return new BlockedUserDto(blockedUserId);
    }

}
