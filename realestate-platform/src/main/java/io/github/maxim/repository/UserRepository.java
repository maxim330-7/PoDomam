package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.User;
import java.util.Optional;
import java.util.List;

public interface UserRepository {
    Optional<User> findById(UUID id);
    User save(User entity);
    void deleteById(UUID id);
    List<User> findAll();
    List<User> findAll(int offset, int size);
    long countAll();
    Optional<User> findByEmail(String email);
    void restore(UUID id);
}
