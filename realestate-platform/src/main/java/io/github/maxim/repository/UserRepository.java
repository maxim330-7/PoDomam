package io.github.maxim.repository;

import io.github.maxim.entity.User;
import java.util.Optional;
import java.util.List;

public interface UserRepository {
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailIncludingDeleted(String email);
    boolean existsByLogin(String login);
    List<User> findAll(int offset, int size);
    long countAll();
}
