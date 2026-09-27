package io.github.maxim.database;

import io.github.maxim.entity.Users;

import java.util.List;
import java.util.Optional;

public interface UsersDatabase {
    Users save(Users entity);
    Optional<Users> findById(Long id);
    List<Users> findAll();
    void deleteById(Long id);
}