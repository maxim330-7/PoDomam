package io.github.maxim.service.serviceimpl;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.security.JwtRequest;
import io.github.maxim.security.JwtResponse;
import io.github.maxim.service.AuthService;
import io.github.maxim.service.UserService;
import org.slf4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserDetailsService userDetailsService;
    private final UserService userService;
    private final JwtTokenManager jwtTokenManager;
    private final AuthenticationManager authenticationManager;
    private final Logger logger;

    public AuthServiceImpl(UserDetailsService userDetailsService,
                           UserService userService,
                           JwtTokenManager jwtTokenManager,
                           AuthenticationManager authenticationManager,
                           Logger logger) {
        this.userDetailsService = userDetailsService;
        this.userService = userService;
        this.jwtTokenManager = jwtTokenManager;
        this.authenticationManager = authenticationManager;
        this.logger = logger;
    }

    @Override
    public ResponseEntity<?> createAuthToken(JwtRequest authRequest){
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    authRequest.getName(),
                    authRequest.getPassword()));
        } catch (BadCredentialsException e) {
            logger.warn("Failed login attempt for email={}", authRequest.getName());
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Неверный логин или пароль");
        } catch (DisabledException e) {
            logger.warn("Login rejected for disabled account: email={}", authRequest.getName());
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Аккаунт удалён");
        }
        UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getName());
        String token = jwtTokenManager.generateToken(userDetails);
        logger.info("Token generated for user: email={}", authRequest.getName());
        return ResponseEntity.ok(new JwtResponse(token));
    }

    @Override
    public ResponseEntity<?> createNewUser(CreateUserDto dto){
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            logger.warn("Registration failed: passwords do not match for email={}", dto.getEmail());
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Пароли не совпадают");
        }
        if (userService.existsByEmail(dto.getEmail())) {
            logger.warn("Registration failed: user with email={} already exists", dto.getEmail());
            throw new ApiException(HttpStatus.CONFLICT, "CONFLICT",
                    "Пользователь с таким email уже существует");
        }
        UserDto createdUser = userService.create(dto);
        logger.info("New user registered successfully: email={}, userId={}", createdUser.getEmail(), createdUser.getUserId());
        return ResponseEntity.ok(createdUser);
    }
}
