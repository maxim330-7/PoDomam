package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.UserModerationLog;
import java.util.List;
import java.util.Optional;

public interface UserModerationLogRepository {
    UserModerationLog save(UserModerationLog entity);
    Optional<UserModerationLog> findById(UUID id);
    List<UserModerationLog> findAll();
    void deleteById(UUID id);
}
