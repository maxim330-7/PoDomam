package io.github.maxim.controller;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.config.WebConfig;
import io.github.maxim.repository.UserRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {WebConfig.class, TestJpaConfig.class})
@WebAppConfiguration
class DialogControllerContextTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private MockMvc mockMvc;
    private UUID buyerId;
    private String buyerEmail;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();

        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.execute(status -> {
            buyerId = createUser("buyer_" + UUID.randomUUID()).getUserId();
            buyerEmail = userRepository.findById(buyerId).orElseThrow().getEmail();
            return null;
        });
    }

    private User createUser(String login) {
        User user = new User();
        user.setFirstName("ChatUser");
        user.setLogin(login);
        user.setEmail(login + "@test.com");
        user.setLastName("Test");
        user.setPasswordHash("hash");
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(RoleType.USER);
        return userRepository.save(user);
    }

    @Test
    void create_ShouldReturnCreatedDialog() throws Exception {
        String json = """
                {
                    "buyerId": %d
                }
                """.formatted(buyerId);

        mockMvc.perform(post("/api/dialogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user(buyerEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.buyerId").value(buyerId))
                .andExpect(jsonPath("$.buyer.userId").value(buyerId))
                .andExpect(jsonPath("$.buyer.firstName").value("ChatUser"))
                .andExpect(jsonPath("$.buyer.email").doesNotExist());
    }

    @Test
    void readOwnDialogs_ShouldReturnJsonArrayWithStatus200() throws Exception {
        mockMvc.perform(get("/api/dialogs/user/{id}", buyerId)
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user(buyerEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }
}
