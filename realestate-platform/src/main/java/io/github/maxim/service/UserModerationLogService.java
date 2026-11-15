package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.UserModerationLogDto;
import java.util.List;

public interface UserModerationLogService {
    UserModerationLogDto create(UserModerationLogDto dto);
    UserModerationLogDto getUserModerationLog(UUID id);
    List<UserModerationLogDto> getAllLogs();
}
