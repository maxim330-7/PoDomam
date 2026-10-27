package io.github.maxim.repository.dao;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(TestJpaConfig.class)
@Transactional
class UserRepositoryJpaImplTest {

    @Autowired UserRepository userRepository;

    private User buildUser(String login) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@test.com");
        user.setLastName("Test");
        user.setPasswordHash("hash");
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(RoleType.USER);
        user.setBlocked(false);
        return user;
    }

    @Test
    void saveAndFindById() {
        User saved = userRepository.save(buildUser("u1"));
        assertNotNull(saved.getUserId());

        Optional<User> found = userRepository.findById(saved.getUserId());
        assertTrue(found.isPresent());
        assertEquals("u1", found.get().getLogin());
    }

    @Test
    void findAll_returnsSavedUsers() {
        userRepository.save(buildUser("u2"));
        userRepository.save(buildUser("u3"));
        assertTrue(userRepository.findAll().size() >= 2);
    }

    @Test
    void findByEmail_returnsMatchingUser() {
        User saved = userRepository.save(buildUser("u4"));
        assertTrue(userRepository.findByEmail("u4@test.com").isPresent());
        assertFalse(userRepository.findByEmail("missing@test.com").isPresent());
        assertEquals(saved.getUserId(), userRepository.findByEmail("u4@test.com").orElseThrow().getUserId());
    }
}
