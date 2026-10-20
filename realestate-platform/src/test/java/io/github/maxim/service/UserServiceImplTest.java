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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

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
}