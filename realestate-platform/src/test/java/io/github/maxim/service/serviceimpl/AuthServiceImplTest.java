package io.github.maxim.service.serviceimpl;

import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.exception.ApiException;
import io.github.maxim.security.JwtRequest;
import io.github.maxim.security.JwtResponse;
import io.github.maxim.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
//Класс тестов: проверяет аутентификации и регистрации.
class AuthServiceImplTest {
    @Mock private UserDetailsService userDetailsService;
    @Mock private UserService userService;
    @Mock private JwtTokenManager jwtTokenManager;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private Logger logger;
    @Mock private UserDetails userDetails;

    @InjectMocks private AuthServiceImpl authService;

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void createAuthToken_shouldReturnGeneratedToken_whenCredentialsAreValid() {
        // Arrange
        JwtRequest request = loginRequest("ivan@example.com", "correct-password");
        when(userDetailsService.loadUserByUsername(request.getName())).thenReturn(userDetails);
        when(jwtTokenManager.generateToken(userDetails)).thenReturn("signed-token");

        // Act
        ResponseEntity<?> response = authService.createAuthToken(request);

        // Assert
        assertEquals("signed-token", ((JwtResponse) response.getBody()).getToken());
        verify(authenticationManager).authenticate(any());
        verify(userDetailsService).loadUserByUsername(request.getName());
        verify(jwtTokenManager).generateToken(userDetails);
    }

    //Проверяет: создание записи отклоняется без верной аутентификации.
    @Test
    void createAuthToken_shouldThrowUnauthorized_whenCredentialsAreInvalid() {
        // Arrange
        JwtRequest request = loginRequest("ivan@example.com", "incorrect-password");
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Invalid credentials"));

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> authService.createAuthToken(request));

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        verifyNoInteractions(userDetailsService, jwtTokenManager);
    }

    //Проверяет: создание записи отклоняется без верной аутентификации.
    @Test
    void createAuthToken_shouldThrowUnauthorized_whenAccountIsDisabled() {
        // Arrange
        JwtRequest request = loginRequest("ivan@example.com", "correct-password");
        when(authenticationManager.authenticate(any())).thenThrow(new DisabledException("Account disabled"));

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> authService.createAuthToken(request));

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        verifyNoInteractions(userDetailsService, jwtTokenManager);
    }

    //Проверяет: создание записи с некорректными данными отклоняется.
    @Test
    void createNewUser_shouldThrowBadRequest_whenPasswordsDoNotMatch() {
        // Arrange
        CreateUserDto dto = registration("ivan@example.com", "first-password", "different-password");

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> authService.createNewUser(dto));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verifyNoInteractions(userService);
    }

    //Проверяет: создание записи при конфликте или повторной записи.
    @Test
    void createNewUser_shouldThrowConflict_whenEmailAlreadyExists() {
        // Arrange
        CreateUserDto dto = registration("ivan@example.com", "same-password", "same-password");
        when(userService.existsByEmail(dto.getEmail())).thenReturn(true);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> authService.createNewUser(dto));

        // Assert
        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        verify(userService).existsByEmail(dto.getEmail());
        verify(userService, never()).create(any());
    }

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void createNewUser_shouldReturnCreatedUser_whenPasswordsMatchAndEmailIsAvailable() {
        // Arrange
        CreateUserDto dto = registration("ivan@example.com", "same-password", "same-password");
        UserDto expected = new UserDto();
        expected.setEmail(dto.getEmail());
        when(userService.existsByEmail(dto.getEmail())).thenReturn(false);
        when(userService.create(dto)).thenReturn(expected);

        // Act
        ResponseEntity<?> response = authService.createNewUser(dto);

        // Assert
        assertSame(expected, response.getBody());
        verify(userService).existsByEmail(dto.getEmail());
        verify(userService).create(dto);
    }

    private static JwtRequest loginRequest(String email, String password) {
        JwtRequest request = new JwtRequest();
        request.setName(email);
        request.setPassword(password);
        return request;
    }

    private static CreateUserDto registration(String email, String password, String confirmation) {
        CreateUserDto dto = new CreateUserDto();
        dto.setEmail(email);
        dto.setPassword(password);
        dto.setConfirmPassword(confirmation);
        return dto;
    }
}
