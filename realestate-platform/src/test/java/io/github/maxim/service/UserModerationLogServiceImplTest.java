package io.github.maxim.service;

import io.github.maxim.repository.UserModerationLogRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.dto.mapper.UserModerationLogMapper;
import io.github.maxim.entity.UserModerationLog;
import io.github.maxim.service.serviceimpl.UserModerationLogServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserModerationLogServiceImplTest {
    @Mock UserModerationLogRepository repository;
    @Mock UserModerationLogMapper mapper;
    @Mock UserRepository userRepository;
    @Mock Logger logger;
    @InjectMocks UserModerationLogServiceImpl service;

    @Test void getAllLogs_shouldUseModerationLogRepositoryAndMapResults() {
        UserModerationLog entity = new UserModerationLog();
        UserModerationLogDto dto = new UserModerationLogDto();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(List.of(dto), service.getAllLogs());
        verify(repository).findAll();
        verify(mapper).toDto(entity);
    }

    @Test void deleteLog_shouldDeleteById() {
        service.deleteLog(14L);
        verify(repository).deleteById(14L);
    }
}
