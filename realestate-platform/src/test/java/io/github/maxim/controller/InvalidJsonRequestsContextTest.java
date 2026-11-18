package io.github.maxim.controller;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import java.util.stream.Stream;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет невалидного JSON.
class InvalidJsonRequestsContextTest extends AbstractControllerIntegrationTest {

    //Проверяет: выполнение сценария с некорректными данными отклоняется.
    @ParameterizedTest(name = "{0} {1} rejects malformed JSON")
    @MethodSource("bodyEndpoints")
    void bodyEndpoint_shouldReturnBadRequest_whenJsonCannotBeParsed(HttpMethod method, String path) throws Exception {
        // Arrange
        var request = request(method, path).contentType(MediaType.APPLICATION_JSON)
                .content("{").with(user("integration@example.com").roles("USER"));

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isBadRequest());
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> bodyEndpoints() {
        String id = "00000000-0000-0000-0000-000000000001";
        return Stream.of(
                arguments(HttpMethod.POST, "/api/auth/login"),
                arguments(HttpMethod.POST, "/api/auth/registration"),
                arguments(HttpMethod.PUT, "/api/users/" + id),
                arguments(HttpMethod.PUT, "/api/users/" + id + "/password"),
                arguments(HttpMethod.POST, "/api/listings"),
                arguments(HttpMethod.PATCH, "/api/listings/" + id + "/status"),
                arguments(HttpMethod.PUT, "/api/listings/" + id),
                arguments(HttpMethod.POST, "/api/buildings"),
                arguments(HttpMethod.PUT, "/api/buildings/" + id),
                arguments(HttpMethod.POST, "/api/images"),
                arguments(HttpMethod.PUT, "/api/images/" + id),
                arguments(HttpMethod.POST, "/api/favorites"),
                arguments(HttpMethod.POST, "/api/dialogs"),
                arguments(HttpMethod.POST, "/api/messages"),
                arguments(HttpMethod.PUT, "/api/messages/" + id),
                arguments(HttpMethod.POST, "/api/blocked-users"),
                arguments(HttpMethod.POST, "/api/business-profiles"),
                arguments(HttpMethod.PUT, "/api/business-profiles/" + id)
        );
    }
}
