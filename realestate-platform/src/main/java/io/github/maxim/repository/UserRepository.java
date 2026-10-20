package io.github.maxim.repository;

import io.github.maxim.entity.User;
import java.util.Optional;
import java.util.List;

public interface UserRepository {
    Optional<User> findById(Long id);
    void deleteById(Long id);
    User save(User entity);
    List<User> findAll();
    Optional<User> findByEmail(String email);
}
