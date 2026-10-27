package io.github.maxim.controller;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.config.WebConfig;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.repository.UserRepository;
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
import org.springframework.web.context.WebApplicationContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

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
class BuildingControllerContextTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired private UserRepository userRepository;
    @Autowired private PlatformTransactionManager transactionManager;

    private MockMvc mockMvc;
    private String userEmail;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();
        new TransactionTemplate(transactionManager).execute(status -> {
            User user = new User();
            user.setLogin("building_" + UUID.randomUUID());
            user.setEmail(user.getLogin() + "@test.com");
            user.setLastName("Test");
            user.setPasswordHash("hash");
            user.setCreatedAt(LocalDateTime.now());
            user.setRole(RoleType.USER);
            userEmail = userRepository.save(user).getEmail();
            return null;
        });
    }

    @Test
    void create_ShouldReturnCreatedBuilding() throws Exception {
        String json = """
                {
                    "wallMaterial": "BRICK",
                    "floorsTotal": 9,
                    "yearBuilt": 2000,
                    "country": "Россия",
                    "region": "Московская область",
                    "locality": "Москва",
                    "street": "Тверская",
                    "houseNumber": "12",
                    "elevator": "PASSENGER",
                    "parking": "GROUND"
                }
                """;

        mockMvc.perform(post("/api/buildings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user(userEmail).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.street").value("Тверская"))
                .andExpect(jsonPath("$.floorsTotal").value(9));
    }

    @Test
    void readAll_ShouldReturnJsonArrayWithStatus200() throws Exception {
        mockMvc.perform(get("/api/buildings")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$").isArray());
    }
}
