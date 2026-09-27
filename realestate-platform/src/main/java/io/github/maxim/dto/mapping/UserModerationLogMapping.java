package io.github.maxim.dto.mapping;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.entity.UserModerationLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserModerationLogMapping {
    UserModerationLogDto toDto(UserModerationLog userModerationLog);
    default UserModerationLog toEntity(UserModerationLogDto userModerationLogDto){
        if (userModerationLogDto == null) return null;
        return new UserModerationLog.Builder(userModerationLogDto.getTargetUser(),
                userModerationLogDto.getPerformedBy(), userModerationLogDto.getEventType())
                .eventAt(userModerationLogDto.getEventAt())
                .description(userModerationLogDto.getDescription())
                .build();
    }
    default void updateEntityFromDto(UserModerationLogDto dto, UserModerationLog entity) {
        if (dto.getEventType() != null) entity.setEventType(dto.getEventType());
        if (dto.getDescription() != null) entity.setDescription(dto.getDescription());
        if (dto.getEventAt() != null) entity.setEventAt(dto.getEventAt());
    }
}
