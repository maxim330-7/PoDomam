package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.ChangePasswordDto;
import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.PublicUserDto;

import java.util.List;
import io.github.maxim.dto.PageResponse;

public interface UserService {
    UserDto create(CreateUserDto dto);
    UserDto getUser(UUID id);
    PublicUserDto getPublicUser(UUID id);
    PageResponse<UserDto> getAllUsers(int page, int size);
    UserDto update(UUID id, UpdateUserDto dto);
    void changePassword(UUID id, ChangePasswordDto dto);
    void deleteUser(UUID id, UUID performedById);
    UserDto setBlocked(UUID id, boolean blocked, UUID performedById);
    UserDto findByEmail(String email);
    boolean existsByEmail(String email);
}
