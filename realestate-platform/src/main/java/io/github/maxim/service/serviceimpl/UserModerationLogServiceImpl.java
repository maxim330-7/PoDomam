package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.UserModerationLogRepository;
import io.github.maxim.repository.UserRepository;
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
import java.util.NoSuchElementException;

@Service
public class UserModerationLogServiceImpl implements UserModerationLogService {
    private final UserModerationLogRepository dao;
    private final UserModerationLogMapper mapping;
    private final UserRepository userRepository;
    private final Logger logger;

    @Autowired
    public UserModerationLogServiceImpl(UserModerationLogRepository dao,
                                        UserModerationLogMapper mapping,
                                        UserRepository userRepository,
                                        Logger logger) {
        this.dao = dao;
        this.mapping = mapping;
        this.userRepository = userRepository;
        this.logger = logger;
    }

    @Override
    @Transactional
    public UserModerationLogDto create(UserModerationLogDto dto) {
        User targetUser = userRepository.findById(dto.getTargetUser())
                .orElseThrow(() -> {
                    logger.warn("Target user not found for moderation log: id={}", dto.getTargetUser());
                    return new NoSuchElementException("User not found: id=" + dto.getTargetUser());
                });
        User performedBy = userRepository.findById(dto.getPerformedBy())
                .orElseThrow(() -> {
                    logger.warn("Performing user not found for moderation log: id={}", dto.getPerformedBy());
                    return new NoSuchElementException("User not found: id=" + dto.getPerformedBy());
                });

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
    public UserModerationLogDto getUserModerationLog(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> {
                    logger.warn("Moderation log not found: id={}", id);
                    return new NoSuchElementException("Log not found: id=" + id);
                });
    }

    @Override
    @Transactional
    public List<UserModerationLogDto> getAllLogs() {
        List<UserModerationLogDto> logs = dao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} moderation logs", logs.size());
        return logs;
    }

    @Override
    @Transactional
    public UserModerationLogDto update(Long id, UserModerationLogDto dto) {
        UserModerationLog existing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Moderation log not found for update: id={}", id);
                    return new NoSuchElementException("Log not found: id=" + id);
                });
        mapping.updateEntityFromDto(dto, existing);
        UserModerationLogDto result = mapping.toDto(dao.save(existing));
        logger.info("Moderation log updated: id={}", id);
        return result;
    }

    @Override
    @Transactional
    public void deleteLog(Long id) {
        dao.deleteById(id);
        logger.info("Moderation log deleted: id={}", id);
    }
}
