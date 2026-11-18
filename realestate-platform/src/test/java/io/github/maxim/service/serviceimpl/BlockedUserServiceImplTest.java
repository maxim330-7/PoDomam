package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.dto.mapper.BlockedUserMapper;
import io.github.maxim.entity.BlockedUser;
import io.github.maxim.entity.User;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.BlockedUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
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
//Класс тестов: проверяет блокировок пользователей.
class BlockedUserServiceImplTest {
    private static final UUID BLOCKER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID BLOCKED_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Mock private BlockedUserRepository blockedUserRepository;
    @Mock private GenericDao<BlockedUser, BlockedUser.BlockedUserId> blockDao;
    @Mock private GenericDao<User, UUID> userDao;
    @Mock private BlockedUserMapper mapper;
    @Mock private Logger logger;
    private BlockedUserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BlockedUserServiceImpl(
                blockedUserRepository,
                blockDao,
                userDao,
                mapper,
                logger
        );
    }

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldPersistBlock_whenBothUsersExist() {
        // Arrange
        User blocker = user(BLOCKER_ID);
        User blocked = user(BLOCKED_ID);
        BlockedUser expectedEntity = new BlockedUser();
        BlockedUserDto expectedDto = new BlockedUserDto();
        when(userDao.find(BLOCKER_ID)).thenReturn(blocker);
        when(userDao.find(BLOCKED_ID)).thenReturn(blocked);
        when(blockDao.save(any(BlockedUser.class))).thenReturn(expectedEntity);
        when(mapper.toDto(expectedEntity)).thenReturn(expectedDto);

        // Act
        BlockedUserDto result = service.create(BLOCKER_ID, BLOCKED_ID);

        // Assert
        assertSame(expectedDto, result);
        verify(blockDao).save(any(BlockedUser.class));
    }

    //Проверяет: создание записи с некорректными данными отклоняется.
    @Test
    void create_shouldThrowBadRequest_whenUserBlocksThemself() {
        // Arrange
        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(BLOCKER_ID, BLOCKER_ID));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(userDao, never()).find(any());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenBlockerDoesNotExist() {
        // Arrange
        when(userDao.find(BLOCKER_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(BLOCKER_ID, BLOCKED_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(blockDao, never()).save(any());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenTargetDoesNotExist() {
        // Arrange
        when(userDao.find(BLOCKER_ID)).thenReturn(user(BLOCKER_ID));
        when(userDao.find(BLOCKED_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(BLOCKER_ID, BLOCKED_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(blockDao, never()).save(any());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getBlock_shouldReturnMappedBlock_whenBlockExists() {
        // Arrange
        BlockedUser block = new BlockedUser();
        BlockedUserDto expected = new BlockedUserDto();
        when(blockedUserRepository.findByBlockedByUserIdAndBlockedUserId(BLOCKER_ID, BLOCKED_ID))
                .thenReturn(Optional.of(block));
        when(mapper.toDto(block)).thenReturn(expected);

        // Act
        BlockedUserDto result = service.getBlock(BLOCKER_ID, BLOCKED_ID);

        // Assert
        assertSame(expected, result);
        verify(blockedUserRepository).findByBlockedByUserIdAndBlockedUserId(BLOCKER_ID, BLOCKED_ID);
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getBlock_shouldThrowNotFound_whenBlockDoesNotExist() {
        // Arrange
        when(blockedUserRepository.findByBlockedByUserIdAndBlockedUserId(BLOCKER_ID, BLOCKED_ID))
                .thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getBlock(BLOCKER_ID, BLOCKED_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllBlocks_shouldMapGenericDaoResults_whenBlocksExist() {
        // Arrange
        BlockedUser block = new BlockedUser();
        BlockedUserDto expected = new BlockedUserDto();
        when(blockDao.findAll()).thenReturn(List.of(block));
        when(mapper.toDto(block)).thenReturn(expected);

        // Act
        List<BlockedUserDto> result = service.getAllBlocks();

        // Assert
        assertEquals(List.of(expected), result);
        verify(blockDao).findAll();
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getBlockedUsersOf_shouldUseBlockerQuery_whenCalled() {
        // Arrange
        BlockedUser block = new BlockedUser();
        BlockedUserDto expected = new BlockedUserDto();
        when(blockedUserRepository.findByBlockedByUserId(BLOCKER_ID)).thenReturn(List.of(block));
        when(mapper.toDto(block)).thenReturn(expected);

        // Act
        List<BlockedUserDto> result = service.getBlockedUsersOf(BLOCKER_ID);

        // Assert
        assertEquals(List.of(expected), result);
        verify(blockedUserRepository).findByBlockedByUserId(BLOCKER_ID);
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getBlockersOf_shouldUseBlockedUserQuery_whenCalled() {
        // Arrange
        BlockedUser block = new BlockedUser();
        BlockedUserDto expected = new BlockedUserDto();
        when(blockedUserRepository.findBlockersOf(BLOCKED_ID)).thenReturn(List.of(block));
        when(mapper.toDto(block)).thenReturn(expected);

        // Act
        List<BlockedUserDto> result = service.getBlockersOf(BLOCKED_ID);

        // Assert
        assertEquals(List.of(expected), result);
        verify(blockedUserRepository).findBlockersOf(BLOCKED_ID);
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteBlock_shouldCallSpecificDeleteQuery_whenBlockIsRemoved() {
        // Arrange
        // Act
        service.deleteBlock(BLOCKER_ID, BLOCKED_ID);

        // Assert
        verify(blockedUserRepository).deleteByBlockedByUserIdAndBlockedUserId(BLOCKER_ID, BLOCKED_ID);
    }

    private static User user(UUID id) {
        User user = new User();
        user.setUserId(id);
        user.setLogin(id.toString());
        user.setEmail(id + "@example.com");
        return user;
    }
}
