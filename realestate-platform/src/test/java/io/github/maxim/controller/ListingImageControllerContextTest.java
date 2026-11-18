package io.github.maxim.controller;

import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет изображений объявлений.
class ListingImageControllerContextTest extends AbstractControllerIntegrationTest {

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldAddImage_whenActorOwnsListing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        String body = "{\"listingId\":\"%s\",\"imageUrl\":\"https://example.test/image.jpg\",\"sortOrder\":1}"
                .formatted(listing.getListingId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/images").contentType(MediaType.APPLICATION_JSON)
                .content(body), owner));

        // Assert
        result.andExpect(status().isCreated()).andExpect(jsonPath("$.listingId").value(listing.getListingId().toString()));
    }

    //Проверяет: создание записи отклоняется без верной аутентификации.
    @Test
    void create_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        String body = "{\"listingId\":\"%s\",\"imageUrl\":\"https://example.test/image.jpg\",\"sortOrder\":1}"
                .formatted(listing.getListingId());

        // Act
        var result = mockMvc.perform(post("/api/images").contentType(MediaType.APPLICATION_JSON).content(body));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: создание записи запрещено без соответствующих прав.
    @Test
    void create_shouldReturnForbidden_whenActorDoesNotOwnListing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        String body = "{\"listingId\":\"%s\",\"imageUrl\":\"https://example.test/image.jpg\",\"sortOrder\":1}"
                .formatted(listing.getListingId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/images").contentType(MediaType.APPLICATION_JSON)
                .content(body), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldReturnUnprocessableEntity_whenRequiredFieldsAreMissing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(post("/api/images").contentType(MediaType.APPLICATION_JSON)
                .content("{}"), owner));

        // Assert
        result.andExpect(status().isUnprocessableEntity());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void read_shouldReturnImageWithoutAuthentication_whenListingIsPublic() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        ListingImage image = persistImage(listing, 1);

        // Act
        var result = mockMvc.perform(get("/api/images/{id}", image.getImageId()));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.imageUrl").value(image.getImageUrl()));
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void read_shouldReturnForbidden_whenImageDoesNotExist() throws Exception {
        // Arrange
        UUID missingId = UUID.fromString("00000000-0000-0000-0000-000000000601");

        // Act
        var result = mockMvc.perform(get("/api/images/{id}", missingId));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void readByListing_shouldReturnImagesWithoutAuthentication_whenListingIsActive() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        persistImage(listing, 1);

        // Act
        var result = mockMvc.perform(get("/api/images/listings/{listingId}", listing.getListingId()));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].sortOrder").value(1));
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void readByListing_shouldReturnForbidden_whenListingIsDraftAndActorIsAnonymous() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.DRAFT);

        // Act
        var result = mockMvc.perform(get("/api/images/listings/{listingId}", listing.getListingId()));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldChangeImage_whenActorOwnsListing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        ListingImage image = persistImage(listing, 1);

        // Act
        var result = mockMvc.perform(asUser(put("/api/images/{id}", image.getImageId())
                .contentType(MediaType.APPLICATION_JSON).content("{\"imageUrl\":\"https://example.test/new.jpg\"}"), owner));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.imageUrl").value("https://example.test/new.jpg"));
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void update_shouldReturnForbidden_whenActorDoesNotOwnListing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        ListingImage image = persistImage(listing, 1);

        // Act
        var result = mockMvc.perform(asUser(put("/api/images/{id}", image.getImageId())
                .contentType(MediaType.APPLICATION_JSON).content("{}"), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void delete_shouldRemoveImage_whenActorOwnsListing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);
        ListingImage image = persistImage(listing, 1);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/images/{id}", image.getImageId()), owner));

        // Assert
        result.andExpect(status().isNoContent());
    }

    private ListingImage persistImage(Listing listing, int sortOrder) {
        ListingImage image = new ListingImage();
        image.setListing(listing);
        image.setImageUrl("https://example.test/image-" + sortOrder + ".jpg");
        image.setSortOrder(sortOrder);
        return inTransaction(() -> imageDao.save(image));
    }
}
