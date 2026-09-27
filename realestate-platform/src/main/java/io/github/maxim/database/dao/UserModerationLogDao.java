package io.github.maxim.database.dao;

import io.github.maxim.database.UserModerationLogDatabase;
import io.github.maxim.entity.UserModerationLog;
import org.springframework.stereotype.Component;

import java.util.*;

import static io.github.maxim.enums.UserEventType.BLOCKED;

@Component
public class UserModerationLogDao implements UserModerationLogDatabase {
    private final Map<Long, UserModerationLog> userLogs = new HashMap<>();
    private long nextId = 1L;

    public UserModerationLogDao() {
        UserModerationLog log1 = new UserModerationLog.Builder(3L, 1L, BLOCKED)
                .description("Admin Maxim BLOCKED Name").build();
        UserModerationLog log2 = new UserModerationLog.Builder(3L, 2L, BLOCKED)
                .build();

        save(log1);
        save(log2);
    }

    @Override
    public UserModerationLog save(UserModerationLog entity) {
        if (entity.getLogId() == null) {
            entity.setLogId(nextId++);
        }
        userLogs.put(entity.getLogId(), entity);
        return entity;
    }

    @Override
    public Optional<UserModerationLog> findById(Long id) {
        return Optional.ofNullable(userLogs.get(id));
    }

    @Override
    public List<UserModerationLog> findAll() {
        return new ArrayList<>(userLogs.values());
    }

    @Override
    public void deleteById(Long id) {
        userLogs.remove(id);
    }
}
