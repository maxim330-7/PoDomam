package io.github.maxim.service;

import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.PublicUserDto;
import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.mapper.UserMapper;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.service.serviceimpl.UserServiceImpl;
import io.github.maxim.service.UserModerationLogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Mock private Logger logger;
    @Mock private UserModerationLogService moderationLogService;
    @Mock private SoftDeleteService softDeleteService;

    @Test
    void create_shouldSaveUserWithRoleAndCreatedAt() {
        CreateUserDto dto = new CreateUserDto();
        dto.setLogin("test");
        dto.setEmail("test@test.com");
        dto.setLastName("Test");
        dto.setPassword("pass");

        User mapped = new User();
        mapped.setLogin("test");
        mapped.setEmail("test@test.com");

        when(userMapper.toEntity(dto)).thenReturn(mapped);
        when(passwordEncoder.encode("pass")).thenReturn("encoded-pass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setUserId(1L);
            return u;
        });
        when(userMapper.toDto(any(User.class))).thenReturn(new UserDto());

        userService.create(dto);

        verify(userRepository).save(any(User.class));

        assertEquals(RoleType.USER, mapped.getRole());
    }

    @Test
    void setBlocked_shouldUpdateBlockedFlagOnUserFromRepository() {
        User existing = new User();
        existing.setUserId(7L);
        when(userRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);
        UserDto expected = new UserDto();
        expected.setBlocked(true);
        when(userMapper.toDto(existing)).thenReturn(expected);

        UserDto result = userService.setBlocked(7L, true, 99L);

        assertEquals(true, existing.isBlocked());
        assertEquals(true, result.isBlocked());
        verify(userRepository).findById(7L);
        verify(userRepository).save(existing);
        verify(userMapper).toDto(existing);
        org.mockito.ArgumentCaptor<io.github.maxim.dto.UserModerationLogDto> logCaptor =
                org.mockito.ArgumentCaptor.forClass(io.github.maxim.dto.UserModerationLogDto.class);
        verify(moderationLogService).create(logCaptor.capture());
        verify(softDeleteService).hideActiveListingsBySeller(7L);
        assertEquals(7L, logCaptor.getValue().getTargetUser());
        assertEquals(99L, logCaptor.getValue().getPerformedBy());
        assertEquals(io.github.maxim.enums.UserEventType.BLOCKED, logCaptor.getValue().getEventType());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void getUser_usesUserRepositoryAndMapsPrivateDto() {
        User user = new User();
        UserDto expected = new UserDto();
        when(userRepository.findById(14L)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(expected);
        assertSame(expected, userService.getUser(14L));
        verify(userRepository).findById(14L);
        verify(userMapper).toDto(user);
    }

    @Test
    void getPublicUser_usesPublicMapper() {
        User user = new User();
        PublicUserDto expected = new PublicUserDto();
        when(userRepository.findById(14L)).thenReturn(Optional.of(user));
        when(userMapper.toPublicUserDto(user)).thenReturn(expected);
        assertSame(expected, userService.getPublicUser(14L));
        verify(userRepository).findById(14L);
        verify(userMapper).toPublicUserDto(user);
        verify(userMapper, never()).toDto(user);
    }

    @Test
    void getAllUsers_usesRepositoryAndMapsEveryUser() {
        User user = new User();
        UserDto dto = new UserDto();
        when(userRepository.findAll()).thenReturn(java.util.List.of(user));
        when(userMapper.toDto(user)).thenReturn(dto);
        assertEquals(java.util.List.of(dto), userService.getAllUsers());
        verify(userRepository).findAll();
        verify(userMapper).toDto(user);
    }

    @Test
    void update_mutatesAndSavesExistingUser() {
        User user = new User();
        UpdateUserDto input = new UpdateUserDto();
        UserDto expected = new UserDto();
        when(userRepository.findById(14L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(expected);
        assertSame(expected, userService.update(14L, input));
        verify(userMapper).updateEntityFromDto(input, user);
        verify(userRepository).save(user);
    }

    @Test
    void deleteUser_delegatesSoftDeletionWithActorId() {
        userService.deleteUser(14L, 2L);
        verify(softDeleteService).deleteUser(14L, 2L);
        verifyNoInteractions(userRepository);
    }

    @Test
    void setBlocked_unchangedStateDoesNotWriteLogOrSave() {
        User existing = new User();
        existing.setUserId(14L);
        existing.setBlocked(true);
        UserDto expected = new UserDto();
        when(userRepository.findById(14L)).thenReturn(Optional.of(existing));
        when(userMapper.toDto(existing)).thenReturn(expected);

        assertSame(expected, userService.setBlocked(14L, true, 2L));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(moderationLogService, softDeleteService);
    }

    @Test
    void setBlocked_unblockingWritesStateAndUnblockedLogWithoutHidingListings() {
        User existing = new User();
        existing.setUserId(14L);
        existing.setBlocked(true);
        when(userRepository.findById(14L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);
        when(userMapper.toDto(existing)).thenReturn(new UserDto());

        userService.setBlocked(14L, false, 2L);

        assertEquals(false, existing.isBlocked());
        verify(userRepository).save(existing);
        verify(softDeleteService, never()).hideActiveListingsBySeller(any());
        org.mockito.ArgumentCaptor<io.github.maxim.dto.UserModerationLogDto> captor =
                org.mockito.ArgumentCaptor.forClass(io.github.maxim.dto.UserModerationLogDto.class);
        verify(moderationLogService).create(captor.capture());
        assertEquals(io.github.maxim.enums.UserEventType.UNBLOCKED, captor.getValue().getEventType());
    }

    @Test
    void findByEmail_usesEmailRepositoryQuery() {
        User user = new User();
        UserDto expected = new UserDto();
        when(userRepository.findByEmail("person@example.com")).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(expected);
        assertSame(expected, userService.findByEmail("person@example.com"));
        verify(userRepository).findByEmail("person@example.com");
        verify(userMapper).toDto(user);
    }

    @Test
    void existsByEmail_returnsWhetherRepositoryFoundUser() {
        when(userRepository.findByEmail("person@example.com")).thenReturn(Optional.empty());
        assertEquals(false, userService.existsByEmail("person@example.com"));
        verify(userRepository).findByEmail("person@example.com");
    }

    @Test
    void getUser_throwsForUnknownId() {
        when(userRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> userService.getUser(404L));
        verify(userMapper, never()).toDto(any());
    }
}
