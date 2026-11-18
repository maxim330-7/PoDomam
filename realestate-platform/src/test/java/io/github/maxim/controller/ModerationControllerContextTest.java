package io.github.maxim.controller;

import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpMethod;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет модерации.
class ModerationControllerContextTest extends AbstractControllerIntegrationTest {
    private static final String MISSING_ID = "00000000-0000-0000-0000-000000000999";

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getModerationListings_shouldReturnOnlyModerationListingsInFifoOrder() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        var building = persistBuilding();
        Listing firstModeration = persistListing(seller, building, ListingStatusType.MODERATION, "old moderation");
        Listing returnedToModeration = persistListing(seller, building, ListingStatusType.MODERATION, "returned moderation");
        persistListing(seller, building, ListingStatusType.DRAFT, "draft listing");
        persistListing(seller, building, ListingStatusType.ACTIVE, "active listing");
        inTransaction(() -> {
            saveHistory(firstModeration, ListingStatusType.DRAFT, ListingStatusType.MODERATION,
                    LocalDateTime.of(2026, 1, 1, 10, 0));
            saveHistory(returnedToModeration, ListingStatusType.DRAFT, ListingStatusType.MODERATION,
                    LocalDateTime.of(2026, 1, 1, 10, 5));
            saveHistory(returnedToModeration, ListingStatusType.MODERATION, ListingStatusType.DRAFT,
                    LocalDateTime.of(2026, 1, 1, 11, 0));
            saveHistory(returnedToModeration, ListingStatusType.DRAFT, ListingStatusType.MODERATION,
                    LocalDateTime.of(2026, 1, 1, 12, 0));
            return null;
        });
        User moderator = persistUser(RoleType.MODERATOR);

        // Act
        var result = mockMvc.perform(asUser(get("/api/moderation/listings").param("page", "0").param("size", "20"), moderator));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("old moderation"))
                .andExpect(jsonPath("$.content[0].status").value("MODERATION"))
                .andExpect(jsonPath("$.content[1].title").value("returned moderation"))
                .andExpect(jsonPath("$.content[1].status").value("MODERATION"));
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void getModerationListings_shouldReturnForbidden_whenActorIsRegularUser() throws Exception {
        // Arrange
        User user = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/moderation/listings"), user));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getSupportDialogs_shouldReturnSupportQueue_whenActorIsModerator() throws Exception {
        // Arrange
        User moderator = persistUser(RoleType.MODERATOR);
        User buyer = persistUser(RoleType.USER);
        Dialog supportDialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(get("/api/moderation/dialogs").param("page", "0").param("size", "20"), moderator));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].dialogId").value(supportDialog.getDialogId().toString()))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void claim_shouldAssignDialogToModerator_whenDialogIsAvailable() throws Exception {
        // Arrange
        User moderator = persistUser(RoleType.MODERATOR);
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(patch("/api/moderation/dialogs/{id}", dialog.getDialogId()), moderator));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedAdminId").value(moderator.getUserId().toString()));
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void release_shouldClearAssignment_whenModeratorReleasesOwnDialog() throws Exception {
        // Arrange
        User moderator = persistUser(RoleType.MODERATOR);
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, moderator);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/moderation/dialogs/{id}", dialog.getDialogId()), moderator));

        // Assert
        result.andExpect(status().isNoContent());
        Dialog reloaded = inTransaction(() -> dialogDao.find(dialog.getDialogId()));
        org.junit.jupiter.api.Assertions.assertNull(reloaded.getAssignedAdmin());
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void release_shouldReturnForbidden_whenAnotherModeratorReleasesAssignedDialog() throws Exception {
        // Arrange
        User assignedModerator = persistUser(RoleType.MODERATOR);
        User anotherModerator = persistUser(RoleType.MODERATOR);
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, assignedModerator);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/moderation/dialogs/{id}", dialog.getDialogId()), anotherModerator));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void release_shouldReturnForbidden_whenDialogIsUnassigned() throws Exception {
        // Arrange
        User moderator = persistUser(RoleType.MODERATOR);
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/moderation/dialogs/{id}", dialog.getDialogId()), moderator));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: выполнение сценария отклоняется без верной аутентификации.
    @ParameterizedTest
    @MethodSource("moderationEndpoints")
    void moderationEndpoint_shouldReturnUnauthorized_whenActorIsAnonymous(HttpMethod method, String path) throws Exception {
        // Arrange
        var request = request(method, path);

        // Act
        var result = mockMvc.perform(request);

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    private void saveHistory(Listing listing, ListingStatusType oldStatus, ListingStatusType newStatus,
                             LocalDateTime updatedAt) {
        ListingStatusHistory history = new ListingStatusHistory();
        history.setListing(listing);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setUpdatedAt(updatedAt);
        historyDao.save(history);
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> moderationEndpoints() {
        return Stream.of(
                arguments(HttpMethod.GET, "/api/moderation/listings"),
                arguments(HttpMethod.GET, "/api/moderation/dialogs"),
                arguments(HttpMethod.PATCH, "/api/moderation/dialogs/" + MISSING_ID),
                arguments(HttpMethod.DELETE, "/api/moderation/dialogs/" + MISSING_ID)
        );
    }
}
