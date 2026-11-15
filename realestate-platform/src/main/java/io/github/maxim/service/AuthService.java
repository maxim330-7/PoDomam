package io.github.maxim.service;

import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.security.JwtRequest;
import org.springframework.http.ResponseEntity;

public interface AuthService {
    ResponseEntity<?> createAuthToken(JwtRequest authRequest);
    ResponseEntity<?> createNewUser(CreateUserDto dto);
}
