package io.github.maxim.service;

import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.PublicUserDto;

import java.util.List;

public interface UserService {
    UserDto create(CreateUserDto dto);
    UserDto getUser(Long id);
    PublicUserDto getPublicUser(Long id);
    List<UserDto> getAllUsers();
    UserDto update(Long id, UpdateUserDto dto);
    void deleteUser(Long id, Long performedById);
    UserDto setBlocked(Long id, boolean blocked, Long performedById);
    UserDto findByEmail(String email);
    boolean existsByEmail(String email);
}
