package io.github.maxim.repository.dao;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.controller.IntegrationTestContextInitializer;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestJpaConfig.class, initializers = IntegrationTestContextInitializer.class)
@TestPropertySource(properties = "encryption.key=unit-test-key-16")
@Transactional
//Класс тестов: проверяет пользователей.
class UserRepositoryJpaImplTest {
    @Autowired private UserRepository userRepository;
    @Autowired private GenericDao<User, UUID> userDao;
    @PersistenceContext private EntityManager entityManager;

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findByEmail_shouldReturnMatchingUser_whenEmailExists() {
        // Arrange
        User saved = userDao.save(user("ivan.login"));
        entityManager.flush();

        // Act
        Optional<User> result = userRepository.findByEmail(saved.getEmail());

        // Assert
        assertEquals(saved.getUserId(), result.orElseThrow().getUserId());
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void findByEmail_shouldReturnEmpty_whenEmailDoesNotExist() {
        // Arrange
        // Act
        Optional<User> result = userRepository.findByEmail("missing@example.com");

        // Assert
        assertEquals(Optional.empty(), result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void existsByLogin_shouldReturnTrue_whenLoginExists() {
        // Arrange
        userDao.save(user("ivan.login"));
        entityManager.flush();

        // Act
        boolean result = userRepository.existsByLogin("ivan.login");

        // Assert
        assertEquals(true, result);
    }

    //Проверяет: проверка условия или подсчёт при отсутствии записи, ожидается 404.
    @Test
    void existsByLogin_shouldReturnFalse_whenLoginDoesNotExist() {
        // Arrange
        // Act
        boolean result = userRepository.existsByLogin("unregistered.login");

        // Assert
        assertEquals(false, result);
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findAll_shouldReturnOnlyRequestedPage_whenOffsetAndSizeAreProvided() {
        // Arrange
        userDao.save(user("page-one.login"));
        userDao.save(user("page-two.login"));
        userDao.save(user("page-three.login"));
        entityManager.flush();

        // Act
        List<User> result = userRepository.findAll(1, 1);

        // Assert
        assertEquals(1, result.size());
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void countAll_shouldReturnNumberOfUsers_whenUsersExist() {
        // Arrange
        userDao.save(user("first.login"));
        userDao.save(user("second.login"));
        entityManager.flush();

        // Act
        long result = userRepository.countAll();

        // Assert
        assertEquals(2L, result);
    }

    private static User user(String login) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        user.setLastName("Петров");
        user.setPasswordHash("encoded-password");
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(RoleType.USER);
        user.setBlocked(false);
        return user;
    }
}
