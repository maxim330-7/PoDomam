package io.github.maxim.service;

import io.github.maxim.dto.CreateUsersDto;
import io.github.maxim.dto.UpdateUsersDto;
import io.github.maxim.dto.UsersDto;

import java.util.List;
import java.util.Optional;

public interface UsersService {
    UsersDto create(CreateUsersDto dto);
    Optional<UsersDto> getUser(Long id);
    List<UsersDto> getAllUsers();
    UsersDto update(Long id, UpdateUsersDto dto);
    void deleteUser(Long id);
}