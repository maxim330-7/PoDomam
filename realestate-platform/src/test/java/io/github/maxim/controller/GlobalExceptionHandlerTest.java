package io.github.maxim.controller;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.config.TestWebConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.web.WebAppConfiguration;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {TestWebConfig.class, TestJpaConfig.class, GlobalExceptionHandlerTest.ErrorControllerConfig.class},
        initializers = IntegrationTestContextInitializer.class)
@WebAppConfiguration
@TestPropertySource(properties = "encryption.key=unit-test-key-16")
@ActiveProfiles("global-exception-test")
//Класс тестов: проверяет обработки ошибок API.
class GlobalExceptionHandlerTest {
    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void buildMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    //Проверяет успешный сценарий: выполнение сценария выполняется ожидаемо.
    @Test
    void handleApiException_shouldReturnErrorEnvelope_whenApiExceptionIsThrown() throws Exception {
        // Arrange
        var request = get("/test-errors/api").with(user("reviewer@example.com").roles("USER"));

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errorCode").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.path").value("/test-errors/api"))
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    //Проверяет: выполнение сценария и возврат ошибки валидации.
    @Test
    void handleValidation_shouldReturnUnprocessableEntity_whenRequestBodyViolatesConstraints() throws Exception {
        // Arrange
        var request = post("/test-errors/validation").with(user("reviewer@example.com").roles("USER"))
                .contentType(MediaType.APPLICATION_JSON).content("{}");

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.status").value(422)).andExpect(jsonPath("$.path").value("/test-errors/validation"))
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    //Проверяет: выполнение сценария и возврат ошибки валидации.
    @Test
    void handleConstraint_shouldReturnUnprocessableEntity_whenMethodParameterViolatesConstraint() throws Exception {
        // Arrange
        var request = get("/test-errors/constraint").param("value", "0")
                .with(user("reviewer@example.com").roles("USER"));

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    //Проверяет: выполнение сценария отклоняется без верной аутентификации.
    @Test
    void handleUnauthorized_shouldReturnUnauthorizedEnvelope_whenAuthenticationExceptionIsThrown() throws Exception {
        // Arrange
        var request = get("/test-errors/unauthorized").with(user("reviewer@example.com").roles("USER"));

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isUnauthorized()).andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.status").value(401)).andExpect(jsonPath("$.path").value("/test-errors/unauthorized"))
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    //Проверяет: выполнение сценария запрещено без соответствующих прав.
    @Test
    void handleForbidden_shouldReturnForbiddenEnvelope_whenAccessDeniedExceptionIsThrown() throws Exception {
        // Arrange
        var request = get("/test-errors/forbidden").with(user("reviewer@example.com").roles("USER"));

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isForbidden()).andExpect(jsonPath("$.errorCode").value("FORBIDDEN"))
                .andExpect(jsonPath("$.status").value(403)).andExpect(jsonPath("$.timestamp").isNumber());
    }

    //Проверяет: выполнение сценария при отсутствии записи, ожидается 404.
    @Test
    void handleNoHandler_shouldReturnNotFoundEnvelope_whenRouteDoesNotExist() throws Exception {
        // Arrange
        var request = get("/test-errors/no-such-route").with(user("reviewer@example.com").roles("USER"));

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isNotFound()).andExpect(jsonPath("$.errorCode").value("NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.path").value("/test-errors/no-such-route"))
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    //Проверяет: выполнение сценария с некорректными данными отклоняется.
    @Test
    void handleUnreadable_shouldReturnBadRequestEnvelope_whenJsonIsMalformed() throws Exception {
        // Arrange
        var request = post("/test-errors/validation").with(user("reviewer@example.com").roles("USER"))
                .contentType(MediaType.APPLICATION_JSON).content("{");

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errorCode").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.timestamp").isNumber());
    }

    //Проверяет: выполнение сценария при конфликте или повторной записи.
    @Test
    void handleConflict_shouldReturnConflictEnvelope_whenDataIntegrityViolationIsThrown() throws Exception {
        // Arrange
        var request = get("/test-errors/conflict").with(user("reviewer@example.com").roles("USER"));

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isConflict()).andExpect(jsonPath("$.errorCode").value("CONFLICT"))
                .andExpect(jsonPath("$.status").value(409)).andExpect(jsonPath("$.timestamp").isNumber());
    }

    //Проверяет успешный сценарий: выполнение сценария выполняется ожидаемо.
    @Test
    void handleAll_shouldReturnInternalServerErrorEnvelope_whenUnexpectedExceptionIsThrown() throws Exception {
        // Arrange
        var request = get("/test-errors/unexpected").with(user("reviewer@example.com").roles("USER"));

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isInternalServerError()).andExpect(jsonPath("$.errorCode").value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.status").value(500)).andExpect(jsonPath("$.timestamp").isNumber());
    }

    @Configuration(proxyBeanMethods = false)
    @Profile("global-exception-test")
    static class ErrorControllerConfig {
        @Bean
        io.github.maxim.testfixtures.GlobalErrorController globalErrorController() {
            return new io.github.maxim.testfixtures.GlobalErrorController();
        }
    }
}
