package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.UserModerationLogDatabase;
import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.dto.mapping.UserModerationLogMapping;
import io.github.maxim.entity.UserModerationLog;
import io.github.maxim.service.UserModerationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Component
public class UserModerationLogServiceImpl implements UserModerationLogService {
    private final UserModerationLogDatabase dao;
    private final UserModerationLogMapping mapping;

    @Autowired
    public UserModerationLogServiceImpl(UserModerationLogDatabase dao, UserModerationLogMapping mapping){
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public UserModerationLogDto create(UserModerationLogDto dto) {
        UserModerationLog entity = mapping.toEntity(dto);
        UserModerationLog saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public Optional<UserModerationLogDto> getUserModerationLog(Long id) {
        return dao.findById(id).map(mapping::toDto);
    }

    @Override
    public List<UserModerationLogDto> getAllLogs() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public UserModerationLogDto update(Long id, UserModerationLogDto dto) {
        UserModerationLog existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Log not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteLog(Long id) {
        dao.deleteById(id);
    }
}
