package io.github.maxim.controller;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.config.WebConfig;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.entity.Dialog;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {WebConfig.class, TestJpaConfig.class})
@WebAppConfiguration
class MessageControllerContextTest {

    @Autowired private WebApplicationContext webApplicationContext;
    @Autowired private UserRepository userRepository;
    @Autowired private DialogRepository dialogRepository;
    @Autowired private PlatformTransactionManager transactionManager;

    private MockMvc mockMvc;
    private UUID dialogId;
    private UUID senderId;
    private String senderEmail;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();

        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.execute(status -> {
            User buyer = createUser("buyer_" + UUID.randomUUID());
            senderId = buyer.getUserId();
            senderEmail = buyer.getEmail();

            Dialog dialog = new Dialog();
            dialog.setBuyer(buyer);
            dialog.setCreatedAt(LocalDateTime.now());
            dialogId = dialogRepository.save(dialog).getDialogId();

            return null;
        });
    }

    private User createUser(String login) {
        User user = new User();
        user.setFirstName("MessageAuthor");
        user.setAvatarUrl("https://example.test/message-author.png");
        user.setLogin(login);
        user.setEmail(login + "@test.com");
        user.setLastName("Test");
        user.setPasswordHash("hash");
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(RoleType.USER);
        return userRepository.save(user);
    }

    @Test
    void create_ShouldReturnCreatedMessage() throws Exception {
        String json = """
                {
                    "dialogId": %d,
                    "senderId": 999999,
                    "encryptedText": "Hello"
                }
                """.formatted(dialogId);

        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user(senderEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dialogId").value(dialogId))
                .andExpect(jsonPath("$.senderId").value(senderId))
                .andExpect(jsonPath("$.encryptedText").value("Hello"));
        // senderId из тела запроса игнорируется; отправителем становится текущий пользователь.
        mockMvc.perform(get("/api/messages/dialogs/{dialogId}", dialogId)
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user(senderEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].senderId").value(senderId));
    }

    @Test
    void readDialogHistory_ShouldReturnJsonArrayWithStatus200() throws Exception {
        mockMvc.perform(get("/api/messages/dialogs/{dialogId}", dialogId)
                        .accept(MediaType.APPLICATION_JSON)
                        .with(user(senderEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }
}
