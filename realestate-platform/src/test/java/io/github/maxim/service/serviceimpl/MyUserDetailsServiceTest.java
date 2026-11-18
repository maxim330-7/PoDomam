package io.github.maxim.service.serviceimpl;

import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.security.MyUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
//Класс тестов: проверяет загрузки учётных записей.
class MyUserDetailsServiceTest {
    private static final String EMAIL = "ivan@example.com";

    @Mock private UserRepository userRepository;
    @Mock private Logger logger;
    @InjectMocks private MyUserDetailsService service;

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void loadUserByUsername_shouldEnableUserReturnedByRepository_whenEmailExists() {
        // Arrange
        User user = user(false);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        // Act
        MyUser result = (MyUser) service.loadUserByUsername(EMAIL);

        // Assert
        assertTrue(result.isEnabled());
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void loadUserByUsername_shouldThrowUsernameNotFound_whenEmailDoesNotExist() {
        // Arrange
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        // Act
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername(EMAIL));

        // Assert
        assertEquals("User not found with email: " + EMAIL, exception.getMessage());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void loadUserByUsername_shouldAllowLogin_whenAccountIsBlocked() {
        // Arrange
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(true)));

        // Act
        MyUser result = (MyUser) service.loadUserByUsername(EMAIL);

        // Assert
        assertTrue(result.isAccountNonLocked());
    }

    private static User user(boolean blocked) {
        User user = new User();
        user.setEmail(EMAIL);
        user.setPasswordHash("encoded-password");
        user.setRole(RoleType.USER);
        user.setBlocked(blocked);
        return user;
    }
}
