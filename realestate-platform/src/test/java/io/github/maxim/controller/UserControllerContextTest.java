package io.github.maxim.controller;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.config.WebConfig;
import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.enums.UserEventType;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.UserModerationLogService;
import io.github.maxim.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {WebConfig.class, TestJpaConfig.class})
@WebAppConfiguration
class UserControllerContextTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserModerationLogService moderationLogService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();
    }

    @Test
    void create_ShouldReturnCreatedUser() throws Exception {
        String json = """
                {
                    "firstName": "Ivan",
                    "lastName": "Sidorov",
                    "login": "sidorov99_test",
                    "email": "sidorov_test@example.com",
                    "password": "qwerty123",
                    "confirmPassword": "qwerty123"
                }
                """;

        mockMvc.perform(post("/api/auth/registration")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ivan"))
                .andExpect(jsonPath("$.login").value("sidorov99_test"))
                .andExpect(jsonPath("$.email").value("sidorov_test@example.com"));
    }

    @Test
    void readAll_ShouldReturnJsonArrayWithStatus200() throws Exception {
        mockMvc.perform(get("/api/users")
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user("admin@test.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void readPublic_shouldExposeOnlyPublicFieldsWithoutAuthentication() throws Exception {
        CreateUserDto create = new CreateUserDto();
        create.setFirstName("Public");
        create.setLastName("Profile");
        create.setLogin("public_" + UUID.randomUUID());
        create.setEmail(create.getLogin() + "@private.test");
        create.setPassword("password");
        create.setDateOfBirth(LocalDate.of(1990, 1, 1));
        create.setPhoneNumber("+79990000000");
        UserDto created = userService.create(create);
        User stored = userRepository.findById(created.getUserId()).orElseThrow();
        stored.setAvatarUrl("https://example.test/avatar.png");
        new TransactionTemplate(transactionManager).execute(status -> userRepository.save(stored));

        mockMvc.perform(get("/api/users/{id}/public", created.getUserId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(created.getUserId()))
                .andExpect(jsonPath("$.login").value(create.getLogin()))
                .andExpect(jsonPath("$.avatarUrl").value("https://example.test/avatar.png"))
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.dateOfBirth").doesNotExist())
                .andExpect(jsonPath("$.phoneNumber").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.role").doesNotExist());
    }

    @Test
    void blockAndUnblock_shouldBeAvailableOnlyToAdministrators() throws Exception {
        User admin = new User();
        admin.setLogin("admin_" + UUID.randomUUID());
        admin.setEmail(admin.getLogin() + "@test.com");
        admin.setLastName("Admin");
        admin.setPasswordHash("hash");
        admin.setCreatedAt(LocalDateTime.now());
        admin.setRole(RoleType.ADMIN);
        admin.setBlocked(false);
        User adminToSave = admin;
        admin = new TransactionTemplate(transactionManager).execute(status -> userRepository.save(adminToSave));
        UUID adminId = admin.getUserId();
        String adminEmail = admin.getEmail();

        CreateUserDto create = new CreateUserDto();
        create.setLogin("block_target_" + System.nanoTime());
        create.setEmail(create.getLogin() + "@test.com");
        create.setLastName("Target");
        create.setPassword("password");
        UserDto target = userService.create(create);

        mockMvc.perform(put("/api/users/{id}/block", target.getUserId())
                        .with(user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertTrue(userService.getUser(target.getUserId()).isBlocked());

        mockMvc.perform(put("/api/users/{id}/unblock", target.getUserId())
                        .with(user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertFalse(userService.getUser(target.getUserId()).isBlocked());

        var targetEvents = moderationLogService.getAllLogs().stream()
                .filter(log -> target.getUserId().equals(log.getTargetUser()))
                .toList();
        org.junit.jupiter.api.Assertions.assertEquals(2, targetEvents.size());
        org.junit.jupiter.api.Assertions.assertEquals(UserEventType.BLOCKED, targetEvents.get(0).getEventType());
        org.junit.jupiter.api.Assertions.assertEquals(UserEventType.UNBLOCKED, targetEvents.get(1).getEventType());
        org.junit.jupiter.api.Assertions.assertTrue(targetEvents.stream()
                .allMatch(log -> adminId.equals(log.getPerformedBy())));

        mockMvc.perform(put("/api/users/{id}/block", target.getUserId())
                        .with(user("user@test.com").roles("USER")))
                .andExpect(status().isForbidden());
    }
}
