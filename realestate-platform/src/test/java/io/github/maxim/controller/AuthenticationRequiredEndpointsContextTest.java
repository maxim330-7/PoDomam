package io.github.maxim.controller;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpMethod;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет требования входа на защищённые маршруты.
class AuthenticationRequiredEndpointsContextTest extends AbstractControllerIntegrationTest {
    private static final String ID = "00000000-0000-0000-0000-000000000001";

    //Проверяет: выполнение сценария отклоняется без верной аутентификации.
    @ParameterizedTest(name = "{0} {1} requires authentication")
    @MethodSource("protectedEndpoints")
    void protectedEndpoint_shouldReturnUnauthorized_whenActorIsAnonymous(HttpMethod method, String path) throws Exception {
        // Arrange
        var request = request(method, path);

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    private static Stream<Arguments> protectedEndpoints() {
        return Stream.of(
                arguments(HttpMethod.GET, "/api/users"),
                arguments(HttpMethod.GET, "/api/users/" + ID),
                arguments(HttpMethod.PUT, "/api/users/" + ID),
                arguments(HttpMethod.PUT, "/api/users/" + ID + "/password"),
                arguments(HttpMethod.DELETE, "/api/users/" + ID),
                arguments(HttpMethod.PUT, "/api/users/" + ID + "/block"),
                arguments(HttpMethod.PUT, "/api/users/" + ID + "/unblock"),
                arguments(HttpMethod.POST, "/api/listings"),
                arguments(HttpMethod.PATCH, "/api/listings/" + ID + "/status"),
                arguments(HttpMethod.PUT, "/api/listings/" + ID),
                arguments(HttpMethod.DELETE, "/api/listings/" + ID),
                arguments(HttpMethod.POST, "/api/buildings"),
                arguments(HttpMethod.PUT, "/api/buildings/" + ID),
                arguments(HttpMethod.DELETE, "/api/buildings/" + ID),
                arguments(HttpMethod.POST, "/api/images"),
                arguments(HttpMethod.PUT, "/api/images/" + ID),
                arguments(HttpMethod.DELETE, "/api/images/" + ID),
                arguments(HttpMethod.GET, "/api/stats"),
                arguments(HttpMethod.GET, "/api/stats/" + ID),
                arguments(HttpMethod.GET, "/api/status-history"),
                arguments(HttpMethod.GET, "/api/status-history/" + ID),
                arguments(HttpMethod.GET, "/api/status-history/listings/" + ID),
                arguments(HttpMethod.POST, "/api/favorites"),
                arguments(HttpMethod.GET, "/api/favorites/users/" + ID),
                arguments(HttpMethod.DELETE, "/api/favorites/listings/" + ID),
                arguments(HttpMethod.POST, "/api/dialogs"),
                arguments(HttpMethod.GET, "/api/dialogs/user/" + ID),
                arguments(HttpMethod.GET, "/api/dialogs/" + ID),
                arguments(HttpMethod.GET, "/api/moderation/dialogs"),
                arguments(HttpMethod.GET, "/api/moderation/listings"),
                arguments(HttpMethod.PATCH, "/api/moderation/dialogs/" + ID),
                arguments(HttpMethod.DELETE, "/api/moderation/dialogs/" + ID),
                arguments(HttpMethod.POST, "/api/messages"),
                arguments(HttpMethod.GET, "/api/messages/" + ID),
                arguments(HttpMethod.GET, "/api/messages/dialogs/" + ID),
                arguments(HttpMethod.PUT, "/api/messages/" + ID),
                arguments(HttpMethod.DELETE, "/api/messages/" + ID),
                arguments(HttpMethod.POST, "/api/blocked-users"),
                arguments(HttpMethod.GET, "/api/blocked-users"),
                arguments(HttpMethod.GET, "/api/blocked-users/blocked-by/" + ID + "/blocked/" + ID),
                arguments(HttpMethod.GET, "/api/blocked-users/by-user/" + ID),
                arguments(HttpMethod.GET, "/api/blocked-users/of-user/" + ID),
                arguments(HttpMethod.DELETE, "/api/blocked-users/blocked-by/" + ID + "/blocked/" + ID),
                arguments(HttpMethod.GET, "/api/user-moderation-logs"),
                arguments(HttpMethod.GET, "/api/user-moderation-logs/" + ID),
                arguments(HttpMethod.POST, "/api/business-profiles"),
                arguments(HttpMethod.PUT, "/api/business-profiles/" + ID),
                arguments(HttpMethod.PATCH, "/api/business-profiles/" + ID + "/verify"),
                arguments(HttpMethod.DELETE, "/api/business-profiles/" + ID)
        );
    }
}
