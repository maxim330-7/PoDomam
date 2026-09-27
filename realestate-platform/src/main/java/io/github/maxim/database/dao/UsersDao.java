package io.github.maxim.database.dao;

import io.github.maxim.database.UsersDatabase;
import io.github.maxim.entity.Users;
import io.github.maxim.enums.RoleType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class UsersDao implements UsersDatabase {
    private final Map<Long, Users> users = new HashMap<>();
    private long nextId = 1L;

    public UsersDao() {
        Users user1 = new Users.Builder("Last name", "Login", "email@gmail.com", "12345")
                .firstName("Name")
                .build();
        Users user2 = new Users.Builder("Doe", "JonDoe", "jondoe@gmail.com", "fenj32n3j42k")
                .firstName("Jon")
                .build();
        Users user3 = new Users.Builder("Shepelev", "multigeddon", "max.shep444@gmail.com", "moeofem2832jdsl")
                .firstName("Maxim")
                .role(RoleType.ADMIN)
                .build();

        save(user1);
        save(user2);
        save(user3);
    }

    @Override
    public Users save(Users entity) {
        if (entity.getUserId() == null) {
            entity.setUserId(nextId++);
        }
        users.put(entity.getUserId(), entity);
        return entity;
    }

    @Override
    public Optional<Users> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public List<Users> findAll() {
        return new ArrayList<>(users.values());
    }

    @Override
    public void deleteById(Long id) {
        users.remove(id);
    }
}