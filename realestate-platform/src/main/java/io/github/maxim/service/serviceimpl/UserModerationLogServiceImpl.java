package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.UserModerationLogRepository;
import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.dto.mapper.UserModerationLogMapper;
import io.github.maxim.entity.UserModerationLog;
import io.github.maxim.service.UserModerationLogService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserModerationLogServiceImpl implements UserModerationLogService {
    private final UserModerationLogRepository dao;
    private final UserModerationLogMapper mapping;

    @Autowired
    public UserModerationLogServiceImpl(UserModerationLogRepository dao, UserModerationLogMapper mapping){
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    @Transactional
    public UserModerationLogDto create(UserModerationLogDto dto) {
        UserModerationLog entity = mapping.toEntity(dto);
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
