package io.github.maxim.service;

import io.github.maxim.repository.UserModerationLogRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.dto.mapper.UserModerationLogMapper;
import io.github.maxim.entity.UserModerationLog;
import io.github.maxim.entity.User;
import io.github.maxim.service.serviceimpl.UserModerationLogServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test void create_shouldResolveBothUsersThenSaveMappedLog() {
        UserModerationLogDto input = new UserModerationLogDto();
        input.setTargetUser(io.github.maxim.TestIds.id(3));
        input.setPerformedBy(io.github.maxim.TestIds.id(4));
        User target = new User();
        User actor = new User();
        UserModerationLog entity = new UserModerationLog();
        UserModerationLogDto expected = new UserModerationLogDto();
        when(userRepository.findById(io.github.maxim.TestIds.id(3))).thenReturn(java.util.Optional.of(target));
        when(userRepository.findById(io.github.maxim.TestIds.id(4))).thenReturn(java.util.Optional.of(actor));
        when(mapper.toEntity(input)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        assertSame(expected, service.create(input));
        assertSame(target, entity.getTargetUser());
        assertSame(actor, entity.getPerformedBy());
        assertNotNull(entity.getEventAt());
        verify(userRepository).findById(io.github.maxim.TestIds.id(3));
        verify(userRepository).findById(io.github.maxim.TestIds.id(4));
        verify(repository).save(entity);
    }

    @Test void getUserModerationLog_shouldFindAndMapById() {
        UserModerationLog entity = new UserModerationLog();
        UserModerationLogDto expected = new UserModerationLogDto();
        when(repository.findById(io.github.maxim.TestIds.id(6))).thenReturn(java.util.Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(expected);
        assertSame(expected, service.getUserModerationLog(io.github.maxim.TestIds.id(6)));
        verify(repository).findById(io.github.maxim.TestIds.id(6));
        verify(mapper).toDto(entity);
    }

    @Test void create_shouldFailWhenEitherUserDoesNotExist() {
        UserModerationLogDto input = new UserModerationLogDto();
        input.setTargetUser(io.github.maxim.TestIds.id(3));
        input.setPerformedBy(io.github.maxim.TestIds.id(4));
        when(userRepository.findById(io.github.maxim.TestIds.id(3))).thenReturn(java.util.Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.create(input));
        verify(userRepository, never()).findById(io.github.maxim.TestIds.id(4));
        verify(repository, never()).save(any());
    }

}
