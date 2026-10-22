package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.mapper.UserMapper;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository dao;
    private final UserMapper userMapping;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository dao,
                           UserMapper userMapping,
                           PasswordEncoder passwordEncoder) {
        this.dao = dao;
        this.userMapping = userMapping;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserDto create(CreateUserDto dto) {
        User entity = userMapping.toEntity(dto);
        entity.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        entity.setCreatedAt(LocalDateTime.now());
        entity.setRole(RoleType.USER);
        entity.setBlocked(false);
        User saved = dao.save(entity);
        return userMapping.toDto(saved);
    }

    @Override
    @Transactional
    public UserDto getUser(Long id) {
        return dao.findById(id)
                .map(userMapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("User not found: id=" + id));
    }

    @Override
    @Transactional
    public List<UserDto> getAllUsers() {
        return dao.findAll().stream()
                .map(userMapping::toDto)
                .toList();
    }

    @Override
    @Transactional
    public UserDto update(Long id, UpdateUserDto dto) {
        User existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: id=" + id));
        userMapping.updateEntityFromDto(dto, existing);
        User updated = dao.save(existing);
        return userMapping.toDto(updated);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        dao.deleteById(id);
    }

    @Override
    @Transactional
    public UserDto setBlocked(Long id, boolean blocked) {
        User user = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: id=" + id));
        user.setBlocked(blocked);
        return userMapping.toDto(dao.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findByEmail(String email){
        User user = dao.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("User not found: email=" + email));
        return userMapping.toDto(user);
    }

    @Override
    public boolean existsByEmail(String email) {
        return dao.findByEmail(email).isPresent();
    }
}