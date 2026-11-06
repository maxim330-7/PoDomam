package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.dto.mapper.UserModerationLogMapper;
import io.github.maxim.entity.User;
import io.github.maxim.entity.UserModerationLog;
import io.github.maxim.service.UserModerationLogService;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserModerationLogServiceImpl implements UserModerationLogService {
    private final GenericDao<UserModerationLog, UUID> dao;
    private final GenericDao<User, UUID> userDao;
    private final UserModerationLogMapper mapping;
    private final Logger logger;

    @Autowired
    public UserModerationLogServiceImpl(GenericDao<UserModerationLog, UUID> dao,
                                        GenericDao<User, UUID> userDao,
                                        UserModerationLogMapper mapping,
                                        Logger logger) {
        this.dao = dao;
        this.userDao = userDao;
        this.mapping = mapping;
        this.logger = logger;
    }

    @Override
    @Transactional
    public UserModerationLogDto create(UserModerationLogDto dto) {
        User targetUser = userDao.find(dto.getTargetUser());
        if (targetUser == null) {
                    logger.warn("Target user not found for moderation log: id={}", dto.getTargetUser());
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + dto.getTargetUser());
        }
        User performedBy = userDao.find(dto.getPerformedBy());
        if (performedBy == null) {
                    logger.warn("Performing user not found for moderation log: id={}", dto.getPerformedBy());
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + dto.getPerformedBy());
        }

        UserModerationLog entity = mapping.toEntity(dto);
        entity.setTargetUser(targetUser);
        entity.setPerformedBy(performedBy);
        if (entity.getEventAt() == null) {
            entity.setEventAt(LocalDateTime.now());
        }

        UserModerationLog saved = dao.save(entity);
        logger.info("Moderation event recorded: logId={}, targetUserId={}, performedBy={}, eventType={}",
                saved.getLogId(),
                targetUser.getUserId(),
                performedBy.getUserId(),
                saved.getEventType());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public UserModerationLogDto getUserModerationLog(UUID id) {
        UserModerationLog log = dao.find(id);
        if (log == null) {
                    logger.warn("Moderation log not found: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Log not found: id=" + id);
        }
        return mapping.toDto(log);
    }

    @Override
    @Transactional
    public List<UserModerationLogDto> getAllLogs() {
        List<UserModerationLogDto> logs = dao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} moderation logs", logs.size());
        return logs;
    }

}
