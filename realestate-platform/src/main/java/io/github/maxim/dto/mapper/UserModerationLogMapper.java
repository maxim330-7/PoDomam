package io.github.maxim.dto.mapper;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.entity.UserModerationLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserModerationLogMapper {

    default UserModerationLogDto toDto(UserModerationLog e) {
        if (e == null) return null;
        UserModerationLogDto dto = new UserModerationLogDto();
        dto.setLogId(e.getLogId());
        dto.setEventType(e.getEventType());
        dto.setEventAt(e.getEventAt());
        dto.setDescription(e.getDescription());
        dto.setTargetUser(e.getTargetUser() != null
                ? e.getTargetUser().getUserId() : null);
        dto.setPerformedBy(e.getPerformedBy() != null
                ? e.getPerformedBy().getUserId() : null);
        return dto;
    }

    default UserModerationLog toEntity(UserModerationLogDto e) {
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
