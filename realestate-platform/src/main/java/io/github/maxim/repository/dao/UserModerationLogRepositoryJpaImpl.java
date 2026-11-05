package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.UserModerationLogRepository;
import io.github.maxim.entity.UserModerationLog;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class UserModerationLogRepositoryJpaImpl extends AbstractDao<UserModerationLog, UUID> implements UserModerationLogRepository {

    public UserModerationLogRepositoryJpaImpl() {
        super(UserModerationLog.class);
    }

    @Override
    public UserModerationLog save(UserModerationLog entity) {
        if (entity.getLogId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public Optional<UserModerationLog> findById(UUID id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<UserModerationLog> findAll() {
        return super.findAll();
    }

    @Override
    public void deleteById(UUID id) {
        super.delete(id);
    }
}
