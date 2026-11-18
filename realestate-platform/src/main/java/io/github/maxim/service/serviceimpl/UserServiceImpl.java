package io.github.maxim.service.serviceimpl;

import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.repository.UserRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.ChangePasswordDto;
import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.PublicUserDto;
import io.github.maxim.dto.mapper.UserMapper;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.service.UserService;
import io.github.maxim.service.UserModerationLogService;
import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.enums.UserEventType;
import org.slf4j.Logger;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.util.Pagination;

@Service
public class UserServiceImpl implements UserService {
    private final GenericDao<User, UUID> userDao;
    private final UserRepository userRepository;
    private final UserMapper userMapping;
    private final PasswordEncoder passwordEncoder;
    private final Logger logger;
    private final UserModerationLogService moderationLogService;
    private final ListingRepository listingRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           GenericDao<User, UUID> userDao,
                           UserMapper userMapping,
                           PasswordEncoder passwordEncoder,
                           Logger logger,
                           UserModerationLogService moderationLogService,
                           ListingRepository listingRepository) {
        this.userRepository = userRepository;
        this.userDao = userDao;
        this.userMapping = userMapping;
        this.passwordEncoder = passwordEncoder;
        this.logger = logger;
        this.moderationLogService = moderationLogService;
        this.listingRepository = listingRepository;
    }

    @Override
    @Transactional
    public UserDto create(CreateUserDto dto) {
        User entity = userMapping.toEntity(dto);
        entity.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        entity.setCreatedAt(LocalDateTime.now());
        entity.setRole(RoleType.USER);
        entity.setBlocked(false);

        String login = dto.getLogin();
        if (login == null || login.isBlank()) {
            login = "user_" + UUID.randomUUID().toString().substring(0, 8);
        } else if (userRepository.existsByLogin(login)) {
            throw new ApiException(HttpStatus.CONFLICT, "LOGIN_TAKEN",
                    "Логин уже занят: " + login);
        }
        entity.setLogin(login);

        User saved = userDao.save(entity);
        logger.info("User created: email={}, userId={}", saved.getEmail(), saved.getUserId());
        return userMapping.toDto(saved);
    }

    @Override
    @Transactional
    public UserDto getUser(UUID id) {
        User user = userDao.find(id);
        if (user == null) {
                    logger.warn("User not found: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + id);
        }
        return userMapping.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicUserDto getPublicUser(UUID id) {
        User user = userDao.find(id);
        if (user == null || user.getDeletedAt() != null) {
                    logger.warn("Public user profile not found: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + id);
        }
        return userMapping.toPublicUserDto(user);
    }

    @Override
    @Transactional
    public PageResponse<UserDto> getAllUsers(int page, int size) {
        int offset = Pagination.offset(page, size);
        List<UserDto> users = userRepository.findAll(offset, size).stream().map(userMapping::toDto).toList();
        long total = userRepository.countAll();
        logger.info("Fetched {} users on page {} of {}", users.size(), page, total);
        return new PageResponse<>(users, page, size, total);
    }

    @Override
    @Transactional
    public UserDto update(UUID id, UpdateUserDto dto) {
        User existing = userDao.find(id);
        if (existing == null) {
                    logger.warn("User not found for update: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + id);
        }
        userMapping.updateEntityFromDto(dto, existing);
        User updated = userDao.update(existing);
        logger.info("User updated: id={}", id);
        return userMapping.toDto(updated);
    }

    @Override
    @Transactional
    public void changePassword(UUID id, ChangePasswordDto dto) {
        User user = userDao.find(id);
        if (user == null) {
            logger.warn("User not found for password change: id={}", id);
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + id);
        }
        if (user.getDeletedAt() != null) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Deleted account cannot change password");
        }
        if (user.isBlocked()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Blocked account cannot change password");
        }
        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPasswordHash())) {
            logger.warn("Password change rejected: wrong current password, userId={}", id);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Текущий пароль неверен");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Пароли не совпадают");
        }
        if (passwordEncoder.matches(dto.getNewPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST",
                    "Новый пароль не должен совпадать с текущим");
        }

        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        userDao.update(user);
        logger.info("Password changed for user: id={}", id);
    }

    @Override
    @Transactional
    public void deleteUser(UUID id, UUID performedById) {
        User user = userDao.find(id);
        if (user == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + id);
        }
        if (user.getDeletedAt() != null) {
            return;
        }
        if (user.getRole() == RoleType.ADMIN || user.getRole() == RoleType.MODERATOR){
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "An employee cannot delete their account");
        }
        user.setDeletedAt(LocalDateTime.now());
        userDao.update(user);
        logger.info("User soft-deleted: id={}", id);
    }

    @Override
    @Transactional
    public UserDto setBlocked(UUID id, boolean blocked, UUID performedById) {
        User user = userDao.find(id);
        if (user == null) {
                    logger.warn("User not found for block operation: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + id);
        }
        if (user.isBlocked() == blocked) {
            logger.info("User block state unchanged: id={}, blocked={}", id, blocked);
            return userMapping.toDto(user);
        }
        user.setBlocked(blocked);
        UserDto result = userMapping.toDto(userDao.update(user));
        if (blocked) {
            listingRepository.hideActiveBySeller(id);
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
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.warn("User not found: email={}", email);
                    return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: email=" + email);
                });
        return userMapping.toDto(user);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
}
