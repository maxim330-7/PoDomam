package io.github.maxim.database.dao;

import io.github.maxim.database.UserModerationLogRepository;
import io.github.maxim.entity.UserModerationLog;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.github.maxim.enums.UserEventType.BLOCKED;

@Repository
public class UserModerationLogRepositoryInMemoryImpl implements UserModerationLogRepository {
    private final Map<Long, UserModerationLog> userLogs = new HashMap<>();
    private long nextId = 1L;

    public UserModerationLogRepositoryInMemoryImpl() {
        UserModerationLog log1 = new UserModerationLog();
        log1.setTargetUser(3L);
        log1.setPerformedBy(1L);
        log1.setEventType(BLOCKED);
        log1.setDescription("Admin Maxim BLOCKED Name");

        UserModerationLog log2 = new UserModerationLog();
        log2.setTargetUser(3L);
        log2.setPerformedBy(2L);
        log2.setEventType(BLOCKED);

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
