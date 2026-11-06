package io.github.maxim.service;

import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.exception.AppError;
import io.github.maxim.security.JwtRequest;
import io.github.maxim.security.JwtResponse;
import io.github.maxim.service.serviceimpl.AuthServiceImpl;
import io.github.maxim.service.serviceimpl.MyUserDetailsService;
import io.github.maxim.util.JwtTokenUtils;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock private UserDetailsService userDetailsService;
    @Mock private UserService userService;
    @Mock private JwtTokenUtils jwtTokenUtils;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private Logger logger;
    @Mock private UserDetails userDetails;

    @InjectMocks private AuthServiceImpl authService;

    @Test
    void createAuthToken_authenticatesAndReturnsGeneratedToken() {
        JwtRequest request = new JwtRequest();
        request.setName("person@example.com");
        request.setPassword("secret");
        when(userDetailsService.loadUserByUsername(request.getName())).thenReturn(userDetails);
        when(jwtTokenUtils.generateToken(userDetails)).thenReturn("signed-token");

        ResponseEntity<?> response = authService.createAuthToken(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("signed-token", ((JwtResponse) response.getBody()).getToken());
        verify(authenticationManager).authenticate(any());
        verify(userDetailsService).loadUserByUsername(request.getName());
        verify(jwtTokenUtils).generateToken(userDetails);
    }

    @Test
    void createAuthToken_returnsUnauthorizedForBadCredentials() {
        JwtRequest request = new JwtRequest();
        request.setName("person@example.com");
        request.setPassword("wrong");
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad credentials"));

        ResponseEntity<?> response = authService.createAuthToken(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED.value(), ((AppError) response.getBody()).getStatus());
        verifyNoInteractions(userDetailsService, jwtTokenUtils);
    }

    @Test
    void createAuthToken_returnsUnauthorizedForDeletedAccount() {
        JwtRequest request = new JwtRequest();
        request.setName("deleted@example.com");
        request.setPassword("secret");
        when(authenticationManager.authenticate(any())).thenThrow(new DisabledException("disabled"));

        ResponseEntity<?> response = authService.createAuthToken(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Аккаунт удалён", ((AppError) response.getBody()).getMessage());
        verifyNoInteractions(userDetailsService, jwtTokenUtils);
    }

    @Test
    void createNewUser_rejectsDifferentPasswordsWithoutCallingUserService() {
        CreateUserDto dto = new CreateUserDto();
        dto.setEmail("person@example.com");
        dto.setPassword("first-pass");
        dto.setConfirmPassword("second-pass");

        ResponseEntity<?> response = authService.createNewUser(dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(userService);
    }

    @Test
    void createNewUser_rejectsDuplicateEmail() {
        CreateUserDto dto = new CreateUserDto();
        dto.setEmail("person@example.com");
        dto.setPassword("same-pass");
        dto.setConfirmPassword("same-pass");
        when(userService.existsByEmail(dto.getEmail())).thenReturn(true);

        ResponseEntity<?> response = authService.createNewUser(dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(userService).existsByEmail(dto.getEmail());
        verify(userService, never()).create(any());
    }

    @Test
    void createNewUser_createsUserAfterValidation() {
        CreateUserDto dto = new CreateUserDto();
        dto.setEmail("person@example.com");
        dto.setPassword("same-pass");
        dto.setConfirmPassword("same-pass");
        UserDto created = new UserDto();
        created.setEmail(dto.getEmail());
        when(userService.existsByEmail(dto.getEmail())).thenReturn(false);
        when(userService.create(dto)).thenReturn(created);

        ResponseEntity<?> response = authService.createNewUser(dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(created, response.getBody());
        verify(userService).existsByEmail(dto.getEmail());
        verify(userService).create(dto);
    }
}
