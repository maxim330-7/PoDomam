package io.github.maxim.controller;

import io.github.maxim.dto.ChangeListingStatusDto;
import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.ListingFilterDto;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.DialogService;
import io.github.maxim.service.ListingService;
import io.github.maxim.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет мягкого удаления.
class SoftDeleteBehaviorTest extends AbstractControllerIntegrationTest {
    @Autowired private UserRepository userRepository;
    @Autowired private UserService userService;
    @Autowired private ListingService listingService;
    @Autowired private DialogService dialogService;
    @Autowired private PasswordEncoder passwordEncoder;

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteUser_shouldSetDeletedAtAndKeepRow_whenUserExists() {
        // Arrange
        User user = persistUser(RoleType.USER);

        // Act
        userService.deleteUser(user.getUserId(), null);

        // Assert
        Object deletedAt = inTransaction(() -> entityManager.createNativeQuery(
                        "SELECT deleted_at FROM users WHERE user_id = :id")
                .setParameter("id", user.getUserId())
                .getSingleResult());
        assertNotNull(deletedAt);
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findByEmail_shouldReturnEmpty_whenUserWasDeleted() {
        // Arrange
        User user = persistUser(RoleType.USER);
        userService.deleteUser(user.getUserId(), null);

        // Act
        var result = userRepository.findByEmail(user.getEmail());

        // Assert
        assertEquals(java.util.Optional.empty(), result);
    }

    //Проверяет: создание записи отклоняется без верной аутентификации.
    @Test
    void createAuthToken_shouldReturnUnauthorized_whenUserWasDeleted() throws Exception {
        // Arrange
        User user = persistUser(RoleType.USER);
        user.setPasswordHash(passwordEncoder.encode("correct-password"));
        inTransaction(() -> userDao.update(user));
        userService.deleteUser(user.getUserId(), null);
        String body = """
                {"name":"%s","password":"correct-password"}
                """.formatted(user.getEmail());

        // Act
        var result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllListings_shouldExcludeListingsOfDeletedSeller_whenOnlyPublic() {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Building building = persistBuilding();
        Listing listing = persistListing(seller, building, ListingStatusType.ACTIVE);
        userService.deleteUser(seller.getUserId(), null);

        // Act
        var result = listingService.getAllListings(null, new ListingFilterDto(), 0, 20);

        // Assert
        assertFalse(result.getContent().stream()
                .anyMatch(item -> item.getListingId().equals(listing.getListingId())));
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteListing_shouldPersistHiddenStatus_whenListingExists() {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Listing listing = persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE);

        // Act
        listingService.deleteListing(listing.getListingId(), seller.getUserId());

        // Assert
        Object statusId = inTransaction(() -> entityManager.createNativeQuery(
                        "SELECT status_id FROM listings WHERE listing_id = :id")
                .setParameter("id", listing.getListingId())
                .getSingleResult());
        assertEquals(4L, ((Number) statusId).longValue());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteListing_shouldSetDeletedAtAndKeepRow_whenListingExists() {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Listing listing = persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE);

        // Act
        listingService.deleteListing(listing.getListingId(), seller.getUserId());

        // Assert
        Object deletedAt = inTransaction(() -> entityManager.createNativeQuery(
                        "SELECT deleted_at FROM listings WHERE listing_id = :id")
                .setParameter("id", listing.getListingId())
                .getSingleResult());
        assertNotNull(deletedAt);
    }

    //Проверяет: изменение данных или состояния с некорректными данными отклоняется.
    @Test
    void changeStatus_shouldThrowBadRequest_whenListingWasDeleted() {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Listing listing = persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE);
        listingService.deleteListing(listing.getListingId(), seller.getUserId());
        ChangeListingStatusDto request = new ChangeListingStatusDto();
        request.setStatus(ListingStatusType.MODERATION);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> listingService.changeStatus(listing.getListingId(), request, seller.getEmail()));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    //Проверяет: создание записи запрещено без соответствующих прав.
    @Test
    void createDialog_shouldThrowForbidden_whenBuyerWasDeleted() {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        userService.deleteUser(buyer.getUserId(), null);
        CreateDialogDto request = new CreateDialogDto();
        request.setBuyerId(buyer.getUserId());

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> dialogService.create(request, buyer.getEmail()));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }

    //Проверяет: создание записи при конфликте или повторной записи.
    @Test
    void createNewUser_shouldReturnConflict_whenEmailAndLoginBelongToDeletedUser() throws Exception {
        // Arrange
        User user = persistUser(RoleType.USER);
        userService.deleteUser(user.getUserId(), null);
        String body = """
                {"firstName":"Иван","lastName":"Петров","login":"%s","email":"%s","password":"same-password","confirmPassword":"same-password"}
                """.formatted(user.getLogin(), user.getEmail());

        // Act
        var result = mockMvc.perform(post("/api/auth/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        // Assert
        result.andExpect(status().isConflict());
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getPublicUser_shouldThrowNotFound_whenUserWasDeleted() {
        // Arrange
        User user = persistUser(RoleType.USER);
        userService.deleteUser(user.getUserId(), null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> userService.getPublicUser(user.getUserId()));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }
}
