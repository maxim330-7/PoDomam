package io.github.maxim.service.serviceimpl;

import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.exception.AppError;
import io.github.maxim.security.JwtRequest;
import io.github.maxim.security.JwtResponse;
import io.github.maxim.service.AuthService;
import io.github.maxim.service.UserService;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;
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
            return new ResponseEntity<>(new AppError(HttpStatus.UNAUTHORIZED.value(), "Неверный логин или пароль"),
                    HttpStatus.UNAUTHORIZED);
        } catch (DisabledException e) {
            logger.warn("Login rejected for disabled account: email={}", authRequest.getName());
            return new ResponseEntity<>(new AppError(HttpStatus.UNAUTHORIZED.value(), "Аккаунт удалён"),
                    HttpStatus.UNAUTHORIZED);
        }
        UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getName());
        String token = jwtTokenManager.generateToken(userDetails);
        logger.info("Token generated for user: email={}", authRequest.getName());
        return ResponseEntity.ok(new JwtResponse(token));
    }

    @Override
    public ResponseEntity<?> createNewUser(CreateUserDto dto){
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            //400
            logger.warn("Registration failed: passwords do not match for email={}", dto.getEmail());
            return new ResponseEntity<>(new AppError(HttpStatus.BAD_REQUEST.value(), "Пароли не совпадают"), HttpStatus.BAD_REQUEST);
        }
        if (userService.existsByEmail(dto.getEmail())) {
            //400
            logger.warn("Registration failed: user with email={} already exists", dto.getEmail());
            return new ResponseEntity<>(new AppError(HttpStatus.BAD_REQUEST.value(), "Пользователь с указанной почтой уже существует"), HttpStatus.BAD_REQUEST);
        }
        UserDto createdUser = userService.create(dto);
        logger.info("New user registered successfully: email={}, userId={}", createdUser.getEmail(), createdUser.getUserId());
        return ResponseEntity.ok(createdUser);
    }
}
