package io.github.maxim.dto.mapper;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.entity.UserModerationLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserModerationLogMapper {
    UserModerationLogDto toDto(UserModerationLog userModerationLog);
    default UserModerationLog toEntity(UserModerationLogDto e){
        if (e == null) return null;
        UserModerationLog log = new UserModerationLog();
        log.setEventType(e.getEventType());
        log.setEventAt(e.getEventAt());
        log.setDescription(e.getDescription());
        return log;
    }

    default void updateEntityFromDto(UserModerationLogDto dto, UserModerationLog entity) {
        if (dto.getEventType() != null) entity.setEventType(dto.getEventType());
        if (dto.getDescription() != null) entity.setDescription(dto.getDescription());
        if (dto.getEventAt() != null) entity.setEventAt(dto.getEventAt());
    }
}
