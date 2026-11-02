package io.github.maxim.service.serviceimpl;

import io.github.maxim.exception.AppError;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.PublicUserDto;
import io.github.maxim.dto.mapper.UserMapper;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.service.SoftDeleteService;
import io.github.maxim.service.UserService;
import io.github.maxim.service.UserModerationLogService;
import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.enums.UserEventType;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository dao;
    private final UserMapper userMapping;
    private final PasswordEncoder passwordEncoder;
    private final Logger logger;
    private final UserModerationLogService moderationLogService;
    private final SoftDeleteService softDeleteService;

    @Autowired
    public UserServiceImpl(UserRepository dao,
                           UserMapper userMapping,
                           PasswordEncoder passwordEncoder,
                           Logger logger,
                           UserModerationLogService moderationLogService,
                           SoftDeleteService softDeleteService) {
        this.dao = dao;
        this.userMapping = userMapping;
        this.passwordEncoder = passwordEncoder;
        this.logger = logger;
        this.moderationLogService = moderationLogService;
        this.softDeleteService = softDeleteService;
    }

    @Override
    @Transactional
    public UserDto create(CreateUserDto dto) {
        User entity = userMapping.toEntity(dto);
        entity.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        entity.setCreatedAt(LocalDateTime.now());
        entity.setRole(RoleType.USER);
        entity.setBlocked(false);

        if (dto.getLogin() == null) {
            entity.setLogin("user" + UUID.randomUUID());
        } else {
            entity.setLogin(dto.getLogin());
        }

        User saved = dao.save(entity);
        logger.info("User created: email={}, userId={}", saved.getEmail(), saved.getUserId());
        return userMapping.toDto(saved);
    }

    @Override
    @Transactional
    public UserDto getUser(Long id) {
        return dao.findById(id)
                .map(userMapping::toDto)
                .orElseThrow(() -> {
                    logger.warn("User not found: id={}", id);
                    return new NoSuchElementException("User not found: id=" + id);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public PublicUserDto getPublicUser(Long id) {
        return dao.findById(id)
                .map(userMapping::toPublicUserDto)
                .orElseThrow(() -> {
                    logger.warn("Public user profile not found: id={}", id);
                    return new NoSuchElementException("User not found: id=" + id);
                });
    }

    @Override
    @Transactional
    public List<UserDto> getAllUsers() {
        List<UserDto> users = dao.findAll().stream()
                .map(userMapping::toDto)
                .toList();
        logger.info("Fetched {} users", users.size());
        return users;
    }

    @Override
    @Transactional
    public UserDto update(Long id, UpdateUserDto dto) {
        User existing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User not found for update: id={}", id);
                    return new NoSuchElementException("User not found: id=" + id);
                });
        userMapping.updateEntityFromDto(dto, existing);
        User updated = dao.save(existing);
        logger.info("User updated: id={}", id);
        return userMapping.toDto(updated);
    }

    @Override
    @Transactional
    public void deleteUser(Long id, Long performedById) {
        softDeleteService.deleteUser(id, performedById);
        logger.info("User deleted: id={}", id);
    }

    @Override
    @Transactional
    public UserDto setBlocked(Long id, boolean blocked, Long performedById) {
        User user = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User not found for block operation: id={}", id);
                    return new NoSuchElementException("User not found: id=" + id);
                });
        if (user.isBlocked() == blocked) {
            logger.info("User block state unchanged: id={}, blocked={}", id, blocked);
            return userMapping.toDto(user);
        }
        user.setBlocked(blocked);
        UserDto result = userMapping.toDto(dao.save(user));
        if (blocked) {
            softDeleteService.hideActiveListingsBySeller(id);
        }

        UserModerationLogDto log = new UserModerationLogDto();
        log.setTargetUser(id);
        log.setPerformedBy(performedById);
        log.setEventType(blocked ? UserEventType.BLOCKED : UserEventType.UNBLOCKED);
        log.setDescription(blocked ? "User blocked by administrator" : "User unblocked by administrator");
        moderationLogService.create(log);
        logger.info("User {}: id={}", blocked ? "blocked" : "unblocked", id);

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findByEmail(String email) {
        User user = dao.findByEmail(email)
                .orElseThrow(() -> {
                    logger.warn("User not found: email={}", email);
                    return new NoSuchElementException("User not found: email=" + email);
                });
        return userMapping.toDto(user);
    }

    @Override
    public boolean existsByEmail(String email) {
        return dao.findByEmail(email).isPresent();
    }
}
