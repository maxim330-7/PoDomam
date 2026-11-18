package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.ChangePasswordDto;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.dto.PublicUserDto;
import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.dto.mapper.UserMapper;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.enums.UserEventType;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.UserModerationLogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
//Класс тестов: проверяет пользователей.
class UserServiceImplTest {
    private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000121");
    private static final UUID ADMIN_ID = UUID.fromString("00000000-0000-0000-0000-000000000122");
    private static final String EMAIL = "ivan@example.com";

    @Mock private UserRepository userRepository;
    @Mock private GenericDao<User, UUID> userDao;
    @Mock private UserMapper mapper;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private Logger logger;
    @Mock private UserModerationLogService moderationLogService;
    @Mock private ListingRepository listingRepository;
    @InjectMocks private UserServiceImpl service;

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldSaveEncodedRegularUser_whenLoginIsAvailable() {
        // Arrange
        CreateUserDto input = createRequest("ivan.login");
        User user = new User();
        UserDto expected = new UserDto();
        when(mapper.toEntity(input)).thenReturn(user);
        when(passwordEncoder.encode("clear-password")).thenReturn("encoded-password");
        when(userRepository.existsByLogin("ivan.login")).thenReturn(false);
        when(userDao.save(user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(expected);

        // Act
        UserDto result = service.create(input);

        // Assert
        assertSame(expected, result);
        verify(userDao).save(user);
    }

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldGenerateLogin_whenProvidedLoginIsBlank() {
        // Arrange
        CreateUserDto input = createRequest(" ");
        User user = new User();
        when(mapper.toEntity(input)).thenReturn(user);
        when(passwordEncoder.encode("clear-password")).thenReturn("encoded-password");
        when(userDao.save(user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(new UserDto());

        // Act
        service.create(input);

        // Assert
        assertEquals(true, user.getLogin().matches("user_[0-9a-f]{8}"));
        verify(userRepository, never()).existsByLogin(any());
    }

    //Проверяет: создание записи при конфликте или повторной записи.
    @Test
    void create_shouldThrowConflict_whenLoginIsAlreadyUsed() {
        // Arrange
        CreateUserDto input = createRequest("ivan.login");
        when(mapper.toEntity(input)).thenReturn(new User());
        when(passwordEncoder.encode("clear-password")).thenReturn("encoded-password");
        when(userRepository.existsByLogin("ivan.login")).thenReturn(true);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input));

        // Assert
        assertEquals("LOGIN_TAKEN", exception.getErrorCode());
        verify(userDao, never()).save(any());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getUser_shouldReturnPrivateDto_whenUserExists() {
        // Arrange
        User user = user();
        UserDto expected = new UserDto();
        when(userDao.find(USER_ID)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(expected);

        // Act
        UserDto result = service.getUser(USER_ID);

        // Assert
        assertSame(expected, result);
        verify(userDao).find(USER_ID);
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getUser_shouldThrowNotFound_whenUserDoesNotExist() {
        // Arrange
        when(userDao.find(USER_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getUser(USER_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getPublicUser_shouldReturnPublicDto_whenUserExists() {
        // Arrange
        User user = user();
        PublicUserDto expected = new PublicUserDto();
        when(userDao.find(USER_ID)).thenReturn(user);
        when(mapper.toPublicUserDto(user)).thenReturn(expected);

        // Act
        PublicUserDto result = service.getPublicUser(USER_ID);

        // Assert
        assertSame(expected, result);
        verify(mapper).toPublicUserDto(user);
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getPublicUser_shouldThrowNotFound_whenUserDoesNotExist() {
        // Arrange
        when(userDao.find(USER_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getPublicUser(USER_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllUsers_shouldReturnRequestedPage_whenUsersExist() {
        // Arrange
        User user = user();
        UserDto expected = new UserDto();
        when(userRepository.findAll(20, 10)).thenReturn(List.of(user));
        when(userRepository.countAll()).thenReturn(1L);
        when(mapper.toDto(user)).thenReturn(expected);

        // Act
        PageResponse<UserDto> result = service.getAllUsers(2, 10);

        // Assert
        assertEquals(List.of(expected), result.getContent());
        verify(userRepository).findAll(20, 10);
        verify(userRepository).countAll();
    }

    //Проверяет: получение или поиск данных с некорректными данными отклоняется.
    @Test
    void getAllUsers_shouldThrowBadRequest_whenPageSizeIsInvalid() {
        // Arrange
        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getAllUsers(0, 0));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(userRepository, never()).findAll(any(Integer.class), any(Integer.class));
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldPersistMappedUser_whenUserExists() {
        // Arrange
        User user = user();
        UpdateUserDto input = new UpdateUserDto();
        UserDto expected = new UserDto();
        when(userDao.find(USER_ID)).thenReturn(user);
        when(userDao.update(user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(expected);

        // Act
        UserDto result = service.update(USER_ID, input);

        // Assert
        assertSame(expected, result);
        verify(mapper).updateEntityFromDto(input, user);
        verify(userDao).update(user);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void update_shouldThrowNotFound_whenUserDoesNotExist() {
        // Arrange
        when(userDao.find(USER_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(USER_ID, new UpdateUserDto()));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(userDao, never()).update(any());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteUser_shouldSetDeletedAtAndUpdateUser_whenUserExists() {
        // Arrange
        User user = user();
        when(userDao.find(USER_ID)).thenReturn(user);

        // Act
        service.deleteUser(USER_ID, ADMIN_ID);

        // Assert
        assertNotNull(user.getDeletedAt());
        verify(userDao).update(user);
        verify(userDao, never()).delete(USER_ID);
    }

    //Проверяет: удаление записи при отсутствии записи, ожидается 404.
    @Test
    void deleteUser_shouldThrowNotFound_whenUserDoesNotExist() {
        // Arrange
        when(userDao.find(USER_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.deleteUser(USER_ID, ADMIN_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(userDao, never()).update(any());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void setBlocked_shouldUpdateAndLogBlock_whenUserWasNotBlocked() {
        // Arrange
        User user = user();
        UserDto expected = new UserDto();
        when(userDao.find(USER_ID)).thenReturn(user);
        when(userDao.update(user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(expected);

        // Act
        UserDto result = service.setBlocked(USER_ID, true, ADMIN_ID);

        // Assert
        assertSame(expected, result);
        verify(listingRepository).hideActiveBySeller(USER_ID);
        verify(moderationLogService).create(any(UserModerationLogDto.class));
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void setBlocked_shouldReturnCurrentUserWithoutWrites_whenBlockStateIsUnchanged() {
        // Arrange
        User user = user();
        user.setBlocked(true);
        UserDto expected = new UserDto();
        when(userDao.find(USER_ID)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(expected);

        // Act
        UserDto result = service.setBlocked(USER_ID, true, ADMIN_ID);

        // Assert
        assertSame(expected, result);
        verify(userDao, never()).update(any());
        verifyNoInteractions(moderationLogService, listingRepository);
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void setBlocked_shouldLogUnblockWithoutHidingListings_whenUserWasBlocked() {
        // Arrange
        User user = user();
        user.setBlocked(true);
        when(userDao.find(USER_ID)).thenReturn(user);
        when(userDao.update(user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(new UserDto());

        // Act
        service.setBlocked(USER_ID, false, ADMIN_ID);

        // Assert
        ArgumentCaptor<UserModerationLogDto> logCaptor = ArgumentCaptor.forClass(UserModerationLogDto.class);
        verify(moderationLogService).create(logCaptor.capture());
        assertEquals(UserEventType.UNBLOCKED, logCaptor.getValue().getEventType());
        verify(listingRepository, never()).hideActiveBySeller(any());
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void setBlocked_shouldThrowNotFound_whenUserDoesNotExist() {
        // Arrange
        when(userDao.find(USER_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.setBlocked(USER_ID, true, ADMIN_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(userDao, never()).update(any());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findByEmail_shouldReturnMappedUser_whenEmailExists() {
        // Arrange
        User user = user();
        UserDto expected = new UserDto();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(mapper.toDto(user)).thenReturn(expected);

        // Act
        UserDto result = service.findByEmail(EMAIL);

        // Assert
        assertSame(expected, result);
        verify(userRepository).findByEmail(EMAIL);
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void findByEmail_shouldThrowNotFound_whenEmailDoesNotExist() {
        // Arrange
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.findByEmail(EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @ParameterizedTest
    @CsvSource({"true", "false"})
    void existsByEmail_shouldReturnRepositoryPresence_whenEmailLookupCompletes(boolean exists) {
        // Arrange
        when(userRepository.findByEmail(EMAIL)).thenReturn(exists ? Optional.of(user()) : Optional.empty());

        // Act
        boolean result = service.existsByEmail(EMAIL);

        // Assert
        assertEquals(exists, result);
        verify(userRepository).findByEmail(EMAIL);
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void changePassword_shouldPersistNewEncodedPassword_whenCurrentPasswordIsValid() {
        // Arrange
        User user = user();
        user.setPasswordHash("old-hash");
        ChangePasswordDto dto = new ChangePasswordDto("old-password", "new-password", "new-password");
        when(userDao.find(USER_ID)).thenReturn(user);
        when(passwordEncoder.matches("old-password", "old-hash")).thenReturn(true);
        when(passwordEncoder.matches("new-password", "old-hash")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");
        when(userDao.update(user)).thenReturn(user);

        // Act
        service.changePassword(USER_ID, dto);

        // Assert
        assertEquals("new-hash", user.getPasswordHash());
        verify(userDao).update(user);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void changePassword_shouldThrowNotFound_whenUserDoesNotExist() {
        // Arrange
        when(userDao.find(USER_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.changePassword(USER_ID, new ChangePasswordDto("old", "new-password", "new-password")));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(userDao, never()).update(any());
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void changePassword_shouldThrowForbidden_whenUserIsDeleted() {
        // Arrange
        User user = user();
        user.setDeletedAt(LocalDateTime.now());
        when(userDao.find(USER_ID)).thenReturn(user);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.changePassword(USER_ID, new ChangePasswordDto("old", "new-password", "new-password")));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(userDao, never()).update(any());
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void changePassword_shouldThrowForbidden_whenUserIsBlocked() {
        // Arrange
        User user = user();
        user.setBlocked(true);
        when(userDao.find(USER_ID)).thenReturn(user);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.changePassword(USER_ID, new ChangePasswordDto("old", "new-password", "new-password")));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(userDao, never()).update(any());
    }

    //Проверяет: изменение данных или состояния отклоняется без верной аутентификации.
    @Test
    void changePassword_shouldThrowUnauthorized_whenCurrentPasswordIsWrong() {
        // Arrange
        User user = user();
        user.setPasswordHash("old-hash");
        when(userDao.find(USER_ID)).thenReturn(user);
        when(passwordEncoder.matches("wrong-password", "old-hash")).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.changePassword(USER_ID,
                        new ChangePasswordDto("wrong-password", "new-password", "new-password")));

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        verify(userDao, never()).update(any());
    }

    //Проверяет: изменение данных или состояния с некорректными данными отклоняется.
    @Test
    void changePassword_shouldThrowBadRequest_whenConfirmationDoesNotMatch() {
        // Arrange
        User user = user();
        user.setPasswordHash("old-hash");
        when(userDao.find(USER_ID)).thenReturn(user);
        when(passwordEncoder.matches("old-password", "old-hash")).thenReturn(true);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.changePassword(USER_ID,
                        new ChangePasswordDto("old-password", "new-password", "different-password")));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(userDao, never()).update(any());
    }

    //Проверяет: изменение данных или состояния с некорректными данными отклоняется.
    @Test
    void changePassword_shouldThrowBadRequest_whenNewPasswordMatchesCurrentPassword() {
        // Arrange
        User user = user();
        user.setPasswordHash("old-hash");
        when(userDao.find(USER_ID)).thenReturn(user);
        when(passwordEncoder.matches("same-password", "old-hash")).thenReturn(true);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.changePassword(USER_ID,
                        new ChangePasswordDto("same-password", "same-password", "same-password")));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(userDao, never()).update(any());
    }

    private static CreateUserDto createRequest(String login) {
        CreateUserDto dto = new CreateUserDto();
        dto.setLogin(login);
        dto.setEmail(EMAIL);
        dto.setLastName("Петров");
        dto.setPassword("clear-password");
        return dto;
    }

    private static User user() {
        User user = new User();
        user.setUserId(USER_ID);
        user.setEmail(EMAIL);
        user.setLogin("ivan.login");
        user.setRole(RoleType.USER);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }
}
