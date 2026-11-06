package io.github.maxim.controller;

import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerContextTest extends AbstractControllerIntegrationTest {
    @org.springframework.beans.factory.annotation.Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void createAuthToken_shouldReturnJwt_whenCredentialsAreCorrect() throws Exception {
        // Arrange
        String email = "login_" + java.util.UUID.randomUUID() + "@example.com";
        User user = persistUser(email, RoleType.USER);
        user.setPasswordHash(passwordEncoder.encode("correct-password"));
        inTransaction(() -> userDao.update(user));
        String body = """
                {"name":"%s","password":"correct-password"}
                """.formatted(email);

        // Act
        var result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void createAuthToken_shouldReturnUnauthorized_whenPasswordIsIncorrect() throws Exception {
        // Arrange
        String email = "invalid_login_" + java.util.UUID.randomUUID() + "@example.com";
        User user = persistUser(email, RoleType.USER);
        user.setPasswordHash(passwordEncoder.encode("correct-password"));
        inTransaction(() -> userDao.update(user));
        String body = """
                {"name":"%s","password":"incorrect-password"}
                """.formatted(email);

        // Act
        var result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        // Assert
        result.andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"));
    }

    @Test
    void createNewUser_shouldReturnCreatedUser_whenRegistrationIsValid() throws Exception {
        // Arrange
        String login = "registration_" + java.util.UUID.randomUUID();
        String email = login + "@example.com";
        String body = registrationBody(login, email, "same-password", "same-password");

        // Act
        var result = mockMvc.perform(post("/api/auth/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value(login))
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void createNewUser_shouldReturnBadRequest_whenPasswordsDoNotMatch() throws Exception {
        // Arrange
        String login = "mismatch_" + java.util.UUID.randomUUID();
        String body = registrationBody(login, login + "@example.com", "first-password", "second-password");

        // Act
        var result = mockMvc.perform(post("/api/auth/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("BAD_REQUEST"));
    }

    @Test
    void createNewUser_shouldReturnConflict_whenEmailAlreadyExists() throws Exception {
        // Arrange
        String email = "duplicate_" + java.util.UUID.randomUUID() + "@example.com";
        persistUser(email, RoleType.USER);
        String body = registrationBody("unique_" + java.util.UUID.randomUUID(), email,
                "same-password", "same-password");

        // Act
        var result = mockMvc.perform(post("/api/auth/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        // Assert
        result.andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("CONFLICT"));
    }

    @Test
    void createNewUser_shouldReturnUnprocessableEntity_whenRequiredFieldsAreInvalid() throws Exception {
        // Arrange
        String body = """
                {"firstName":"I","lastName":"P","login":"bad","email":"not-an-email","password":"short"}
                """;

        // Act
        var result = mockMvc.perform(post("/api/auth/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        // Assert
        result.andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    private static String registrationBody(String login, String email, String password, String confirmation) {
        return """
                {"firstName":"Иван","lastName":"Петров","login":"%s","email":"%s","password":"%s","confirmPassword":"%s"}
                """.formatted(login, email, password, confirmation);
    }
}
