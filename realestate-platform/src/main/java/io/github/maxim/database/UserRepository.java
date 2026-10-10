package io.github.maxim.database;

import io.github.maxim.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User entity);
    Optional<User> findById(Long id);
    List<User> findAll();
    void deleteById(Long id);
}