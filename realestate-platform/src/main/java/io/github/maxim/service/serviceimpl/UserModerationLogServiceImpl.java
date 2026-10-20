package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.UserModerationLogRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.dto.mapper.UserModerationLogMapper;
import io.github.maxim.entity.User;
import io.github.maxim.entity.UserModerationLog;
import io.github.maxim.service.UserModerationLogService;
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

    @Autowired
    public UserModerationLogServiceImpl(UserModerationLogRepository dao,
                                        UserModerationLogMapper mapping,
                                        UserRepository userRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserModerationLogDto create(UserModerationLogDto dto) {
        User targetUser = userRepository.findById(dto.getTargetUser())
                .orElseThrow(() -> new NoSuchElementException(
                        "User not found: id=" + dto.getTargetUser()));
        User performedBy = userRepository.findById(dto.getPerformedBy())
                .orElseThrow(() -> new NoSuchElementException(
                        "User not found: id=" + dto.getPerformedBy()));

        UserModerationLog entity = mapping.toEntity(dto);
        entity.setTargetUser(targetUser);
        entity.setPerformedBy(performedBy);
        if (entity.getEventAt() == null) {
            entity.setEventAt(LocalDateTime.now());
        }

        UserModerationLog saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public UserModerationLogDto getUserModerationLog(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Log not found: id=" + id));
    }

    @Override
    @Transactional
    public List<UserModerationLogDto> getAllLogs() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public UserModerationLogDto update(Long id, UserModerationLogDto dto) {
        UserModerationLog existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Log not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteLog(Long id) {
        dao.deleteById(id);
    }
}
