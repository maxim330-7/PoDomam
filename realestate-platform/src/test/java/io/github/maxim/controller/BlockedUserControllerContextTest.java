package io.github.maxim.controller;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.config.WebConfig;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.BlockedUserService;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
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

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {WebConfig.class, TestJpaConfig.class})
@WebAppConfiguration
class BlockedUserControllerContextTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BlockedUserService blockedUserService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private MockMvc mockMvc;
    private Long user1Id;
    private Long user2Id;
    private String user1Email;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();

        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.execute(status -> {
            user1Id = createUser("u1_" + UUID.randomUUID()).getUserId();
            user1Email = userRepository.findById(user1Id).orElseThrow().getEmail();
            user2Id = createUser("u2_" + UUID.randomUUID()).getUserId();
            return null;
        });
    }

    private User createUser(String login) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@test.com");
        user.setLastName("Test");
        user.setPasswordHash("hash");
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(RoleType.USER);
        return userRepository.save(user);
    }

    @Test
    void create_ShouldReturnBlockedUser() throws Exception {
        String json = """
                {
                    "blockedByUserId": %d,
                    "blockedUserId": %d
                }
                """.formatted(user2Id, user2Id);

        mockMvc.perform(post("/api/blocked-users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user(user1Email).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blockedUserId").value(user2Id));
        assertEquals(user2Id, blockedUserService.getBlock(user1Id, user2Id).getBlockedUserId());
    }

    @Test
    void readAll_ShouldReturnJsonArrayWithStatus200() throws Exception {
        mockMvc.perform(get("/api/blocked-users")
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user("admin@test.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$").isArray());
    }
}
