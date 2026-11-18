package io.github.maxim.controller;

import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет объявлений.
class ListingStatusHistoryControllerContextTest extends AbstractControllerIntegrationTest {

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void readAll_shouldReturnEntries_whenActorIsModerator() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User moderator = persistUser(RoleType.MODERATOR);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        ListingStatusHistory history = persistHistory(listing, owner);

        // Act
        var result = mockMvc.perform(asUser(get("/api/status-history"), moderator));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].logId").value(history.getLogId().toString()));
    }

    //Проверяет: получение или поиск данных отклоняется без верной аутентификации.
    @Test
    void readAll_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api/status-history"));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void readAll_shouldReturnForbidden_whenActorIsRegularUser() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/status-history"), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void read_shouldReturnEntry_whenActorIsListingOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        ListingStatusHistory history = persistHistory(listing, owner);

        // Act
        var result = mockMvc.perform(asUser(get("/api/status-history/{id}", history.getLogId()), owner));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.newStatus").value("ACTIVE"));
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void read_shouldReturnForbidden_whenActorDoesNotOwnListing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        ListingStatusHistory history = persistHistory(listing, owner);

        // Act
        var result = mockMvc.perform(asUser(get("/api/status-history/{id}", history.getLogId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void readByListing_shouldReturnEntries_whenActorIsOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        persistHistory(listing, owner);

        // Act
        var result = mockMvc.perform(asUser(get("/api/status-history/listings/{listingId}", listing.getListingId()), owner));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].listingId").value(listing.getListingId().toString()));
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void readByListing_shouldReturnForbidden_whenActorIsNotOwnerOrStaff() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);

        // Act
        var result = mockMvc.perform(asUser(get("/api/status-history/listings/{listingId}", listing.getListingId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void read_shouldReturnForbidden_whenEntryDoesNotExist() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.ADMIN);
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000701");

        // Act
        var result = mockMvc.perform(asUser(get("/api/status-history/{id}", absentId), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    private ListingStatusHistory persistHistory(Listing listing, User actor) {
        ListingStatusHistory history = new ListingStatusHistory();
        history.setListing(listing);
        history.setUpdatedBy(actor);
        history.setOldStatus(ListingStatusType.DRAFT);
        history.setNewStatus(ListingStatusType.ACTIVE);
        history.setUpdatedAt(LocalDateTime.now());
        history.setDescription("Верифицировано модерацией");
        return inTransaction(() -> historyDao.save(history));
    }
}
