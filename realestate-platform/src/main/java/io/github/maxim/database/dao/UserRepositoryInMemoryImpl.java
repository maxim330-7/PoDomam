package io.github.maxim.database.dao;

import io.github.maxim.database.UserRepository;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserRepositoryInMemoryImpl implements UserRepository {
    private final Map<Long, User> users = new HashMap<>();
    private long nextId = 1L;

    public UserRepositoryInMemoryImpl() {
        User user = new User();
        user.setFirstName("Name");
        user.setLastName("Last name");
        user.setLogin("Login");
        user.setEmail("email@gmail.com");
        user.setPasswordHash(BCrypt.hashpw("12345", BCrypt.gensalt()));
        save(user);

        User user2 = new User();
        user2.setFirstName("Jon");
        user2.setLastName("Doe");
        user2.setLogin("JonDoe");
        user2.setEmail("jondoe@gmail.com");
        user2.setPasswordHash(BCrypt.hashpw("fenj32n3j42k", BCrypt.gensalt()));
        save(user2);

        User user3 = new User();
        user3.setFirstName("Maxim");
        user3.setLastName("Shepelev");
        user3.setLogin("multigeddon");
        user3.setEmail("max.shep444@gmail.com");
        user3.setPasswordHash(BCrypt.hashpw("moeofem2832jdsl", BCrypt.gensalt()));
        user3.setRole(RoleType.ADMIN);
        save(user3);
    }

    @Override
    public User save(User entity) {
        if (entity.getUserId() == null) {
            entity.setUserId(nextId++);
        }
        users.put(entity.getUserId(), entity);
        return entity;
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    @Override
    public void deleteById(Long id) {
        users.remove(id);
    }
}