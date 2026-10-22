package io.github.maxim.service;

import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.entity.User;

import java.util.List;

public interface UserService {
    UserDto create(CreateUserDto dto);
    UserDto getUser(Long id);
    List<UserDto> getAllUsers();
    UserDto update(Long id, UpdateUserDto dto);
    void deleteUser(Long id);
    User findByEmail(String email);
}