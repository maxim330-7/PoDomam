package io.github.maxim.repository.dao;

import io.github.maxim.entity.UserModerationLog;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class UserModerationLogDaoJpaImpl extends AbstractDao<UserModerationLog, UUID> {
    public UserModerationLogDaoJpaImpl() { super(UserModerationLog.class); }
}
