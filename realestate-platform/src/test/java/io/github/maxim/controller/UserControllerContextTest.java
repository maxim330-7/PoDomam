package io.github.maxim.controller;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.config.WebConfig;
import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UserDto;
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
import org.springframework.web.context.WebApplicationContext;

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
                    "password": "qwerty123"
                }
                """;

        mockMvc.perform(post("/api/users")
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
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void blockAndUnblock_shouldBeAvailableOnlyToAdministrators() throws Exception {
        CreateUserDto create = new CreateUserDto();
        create.setLogin("block_target_" + System.nanoTime());
        create.setEmail(create.getLogin() + "@test.com");
        create.setLastName("Target");
        create.setPassword("password");
        UserDto target = userService.create(create);

        mockMvc.perform(put("/api/users/{id}/block", target.getUserId())
                        .with(user("admin@test.com").roles("ADMIN")))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertTrue(userService.getUser(target.getUserId()).isBlocked());

        mockMvc.perform(put("/api/users/{id}/unblock", target.getUserId())
                        .with(user("admin@test.com").roles("ADMIN")))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertFalse(userService.getUser(target.getUserId()).isBlocked());

        mockMvc.perform(put("/api/users/{id}/block", target.getUserId())
                        .with(user("user@test.com").roles("USER")))
                .andExpect(status().isForbidden());
    }
}
