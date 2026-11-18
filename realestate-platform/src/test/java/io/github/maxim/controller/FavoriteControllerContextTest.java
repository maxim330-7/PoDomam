package io.github.maxim.controller;

import io.github.maxim.entity.Favorite;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет избранного.
class FavoriteControllerContextTest extends AbstractControllerIntegrationTest {

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldAddListingToCurrentUsersFavorites_whenListingExists() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        String body = "{\"listingId\":\"%s\",\"userId\":\"%s\"}"
                .formatted(listing.getListingId(), owner.getUserId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/favorites").contentType(MediaType.APPLICATION_JSON)
                .content(body), actor));

        // Assert
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(actor.getUserId().toString()))
                .andExpect(jsonPath("$.listingId").value(listing.getListingId().toString()));
    }

    //Проверяет: создание записи отклоняется без верной аутентификации.
    @Test
    void create_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        String body = "{\"listingId\":\"%s\"}".formatted(listing.getListingId());

        // Act
        var result = mockMvc.perform(post("/api/favorites").contentType(MediaType.APPLICATION_JSON).content(body));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldReturnNotFound_whenListingDoesNotExist() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        String body = "{\"listingId\":\"00000000-0000-0000-0000-000000000501\"}";

        // Act
        var result = mockMvc.perform(asUser(post("/api/favorites").contentType(MediaType.APPLICATION_JSON)
                .content(body), actor));

        // Assert
        result.andExpect(status().isNotFound());
    }

    //Проверяет: создание записи с некорректными данными отклоняется.
    @Test
    void create_shouldReturnBadRequest_whenBodyIsMalformed() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(post("/api/favorites").contentType(MediaType.APPLICATION_JSON)
                .content("{"), actor));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void readByUser_shouldReturnFavorites_whenActorIsOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        persistFavorite(owner, listing);

        // Act
        var result = mockMvc.perform(asUser(get("/api/favorites/users/{userId}", owner.getUserId()), owner));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].listingId").value(listing.getListingId().toString()));
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void readByUser_shouldReturnForbidden_whenActorRequestsAnotherUsersFavorites() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/favorites/users/{userId}", owner.getUserId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void readByUser_shouldReturnFavorites_whenActorIsAdmin() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User admin = persistUser(RoleType.ADMIN);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        persistFavorite(owner, listing);

        // Act
        var result = mockMvc.perform(asUser(get("/api/favorites/users/{userId}", owner.getUserId()), admin));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].listingId").value(listing.getListingId().toString()));
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void delete_shouldRemoveCurrentUsersFavorite_whenFavoriteExists() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        persistFavorite(actor, listing);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/favorites/listings/{listingId}", listing.getListingId()), actor));

        // Assert
        result.andExpect(status().isNoContent());
    }

    private Favorite persistFavorite(User user, Listing listing) {
        Favorite favorite = new Favorite();
        favorite.setId(new Favorite.FavoriteId(listing.getListingId(), user.getUserId()));
        favorite.setListing(listing);
        favorite.setUser(user);
        favorite.setCreatedAt(LocalDateTime.now());
        return inTransaction(() -> favoriteDao.save(favorite));
    }
}
