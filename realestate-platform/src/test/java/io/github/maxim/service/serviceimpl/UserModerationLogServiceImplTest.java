package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.dto.mapper.UserModerationLogMapper;
import io.github.maxim.entity.User;
import io.github.maxim.entity.UserModerationLog;
import io.github.maxim.exception.ApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserModerationLogServiceImplTest {
    private static final UUID TARGET_ID = UUID.fromString("00000000-0000-0000-0000-000000000111");
    private static final UUID ACTOR_ID = UUID.fromString("00000000-0000-0000-0000-000000000112");
    private static final UUID LOG_ID = UUID.fromString("00000000-0000-0000-0000-000000000113");

    @Mock private GenericDao<UserModerationLog, UUID> logDao;
    @Mock private GenericDao<User, UUID> userDao;
    @Mock private UserModerationLogMapper mapper;
    @Mock private Logger logger;
    private UserModerationLogServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserModerationLogServiceImpl(
                logDao,
                userDao,
                mapper,
                logger
        );
    }

    @Test
    void create_shouldSaveLogForBothUsers_whenUsersExist() {
        // Arrange
        UserModerationLogDto input = request();
        UserModerationLog entity = new UserModerationLog();
        UserModerationLogDto expected = new UserModerationLogDto();
        when(userDao.find(TARGET_ID)).thenReturn(new User());
        when(userDao.find(ACTOR_ID)).thenReturn(new User());
        when(mapper.toEntity(input)).thenReturn(entity);
        when(logDao.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        // Act
        UserModerationLogDto result = service.create(input);

        // Assert
        assertSame(expected, result);
        verify(logDao).save(entity);
    }

    @Test
    void create_shouldThrowNotFound_whenTargetUserDoesNotExist() {
        // Arrange
        when(userDao.find(TARGET_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(request()));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(userDao, never()).find(ACTOR_ID);
        verify(logDao, never()).save(any());
    }

    @Test
    void create_shouldThrowNotFound_whenPerformingUserDoesNotExist() {
        // Arrange
        when(userDao.find(TARGET_ID)).thenReturn(new User());
        when(userDao.find(ACTOR_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(request()));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(logDao, never()).save(any());
    }

    @Test
    void create_shouldKeepProvidedEventTime_whenDtoAlreadyContainsEventTime() {
        // Arrange
        LocalDateTime eventTime = LocalDateTime.of(2026, 10, 1, 12, 0);
        UserModerationLog entity = new UserModerationLog();
        entity.setEventAt(eventTime);
        when(userDao.find(TARGET_ID)).thenReturn(new User());
        when(userDao.find(ACTOR_ID)).thenReturn(new User());
        when(mapper.toEntity(any(UserModerationLogDto.class))).thenReturn(entity);
        when(logDao.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(new UserModerationLogDto());

        // Act
        service.create(request());

        // Assert
        assertEquals(eventTime, entity.getEventAt());
        verify(logDao).save(entity);
    }

    @Test
    void getUserModerationLog_shouldReturnMappedLog_whenLogExists() {
        // Arrange
        UserModerationLog log = new UserModerationLog();
        UserModerationLogDto expected = new UserModerationLogDto();
        when(logDao.find(LOG_ID)).thenReturn(log);
        when(mapper.toDto(log)).thenReturn(expected);

        // Act
        UserModerationLogDto result = service.getUserModerationLog(LOG_ID);

        // Assert
        assertSame(expected, result);
        verify(logDao).find(LOG_ID);
    }

    @Test
    void getUserModerationLog_shouldThrowNotFound_whenLogDoesNotExist() {
        // Arrange
        when(logDao.find(LOG_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getUserModerationLog(LOG_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    @Test
    void getAllLogs_shouldMapGenericDaoRows_whenLogsExist() {
        // Arrange
        UserModerationLog log = new UserModerationLog();
        UserModerationLogDto expected = new UserModerationLogDto();
        when(logDao.findAll()).thenReturn(List.of(log));
        when(mapper.toDto(log)).thenReturn(expected);

        // Act
        List<UserModerationLogDto> result = service.getAllLogs();

        // Assert
        assertEquals(List.of(expected), result);
        verify(logDao).findAll();
    }

    private static UserModerationLogDto request() {
        UserModerationLogDto dto = new UserModerationLogDto();
        dto.setTargetUser(TARGET_ID);
        dto.setPerformedBy(ACTOR_ID);
        return dto;
    }
}
