package io.github.maxim.dto.mapper;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.entity.UserModerationLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserModerationLogMapper {
    UserModerationLogDto toDto(UserModerationLog userModerationLog);
    default UserModerationLog toEntity(UserModerationLogDto userModerationLogDto){
        if (userModerationLogDto == null) return null;
        UserModerationLog log = new UserModerationLog();
        log.setTargetUser(userModerationLogDto.getTargetUser());
        log.setPerformedBy(userModerationLogDto.getPerformedBy());
        log.setEventType(userModerationLogDto.getEventType());
        log.setEventAt(userModerationLogDto.getEventAt());
        log.setDescription(userModerationLogDto.getDescription());
        return log;
    }
    default void updateEntityFromDto(UserModerationLogDto dto, UserModerationLog entity) {
        if (dto.getEventType() != null) entity.setEventType(dto.getEventType());
        if (dto.getDescription() != null) entity.setDescription(dto.getDescription());
        if (dto.getEventAt() != null) entity.setEventAt(dto.getEventAt());
    }
}
