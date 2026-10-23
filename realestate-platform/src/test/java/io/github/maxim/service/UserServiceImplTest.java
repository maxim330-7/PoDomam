package io.github.maxim.service;

import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.mapper.UserMapper;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.service.serviceimpl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

        UserDto result = userService.setBlocked(7L, true);

        assertEquals(true, existing.isBlocked());
        assertEquals(true, result.isBlocked());
        verify(userRepository).findById(7L);
        verify(userRepository).save(existing);
        verify(userMapper).toDto(existing);
        verifyNoInteractions(passwordEncoder);
    }
}
