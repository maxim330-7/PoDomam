package io.github.maxim.database;

import io.github.maxim.entity.User;
import java.util.Optional;
import java.util.List;

public interface UserRepository {
    Optional<User> findById(Long id);
    void deleteById(Long id);
    User save(User entity);
    List<User> findAll(); // Этот метод мы унаследуем из AbstractDao
}
