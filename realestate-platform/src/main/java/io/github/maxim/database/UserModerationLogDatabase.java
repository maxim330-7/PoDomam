package io.github.maxim.database;

import io.github.maxim.entity.UserModerationLog;
import java.util.List;
import java.util.Optional;

public interface UserModerationLogDatabase {
    UserModerationLog save(UserModerationLog entity);
    Optional<UserModerationLog> findById(Long id);
    List<UserModerationLog> findAll();
    void deleteById(Long id);
}
