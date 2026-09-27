package io.github.maxim.service;

import io.github.maxim.dto.UserModerationLogDto;
import java.util.List;
import java.util.Optional;

public interface UserModerationLogService {
    UserModerationLogDto create(UserModerationLogDto dto);
    Optional<UserModerationLogDto> getUserModerationLog(Long id);
    List<UserModerationLogDto> getAllLogs();
    UserModerationLogDto update(Long id, UserModerationLogDto dto);
    void deleteLog(Long id);
}
