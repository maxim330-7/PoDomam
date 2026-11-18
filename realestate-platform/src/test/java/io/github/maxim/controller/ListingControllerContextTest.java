package io.github.maxim.controller;

import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

//Класс тестов: проверяет объявлений.
class ListingControllerContextTest extends AbstractControllerIntegrationTest {

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldCreateDraftForAuthenticatedSeller_whenBodyIsValid() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Building building = persistBuilding();

        // Act
        var result = mockMvc.perform(asUser(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createListingBody(seller.getUserId(), building.getBuildingId())), seller));

        // Assert
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.sellerId").value(seller.getUserId().toString()));
    }

    //Проверяет: создание записи отклоняется без верной аутентификации.
    @Test
    void create_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        Building building = persistBuilding();
        User seller = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createListingBody(seller.getUserId(), building.getBuildingId())));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldReturnUnprocessableEntity_whenRequiredFieldsAreMissing() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"sellerId\":\"" + seller.getUserId() + "\"}"), seller));

        // Assert
        result.andExpect(status().isUnprocessableEntity());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldReturnNotFound_whenBuildingDoesNotExist() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        UUID absentBuildingId = UUID.fromString("00000000-0000-0000-0000-000000000213");

        // Act
        var result = mockMvc.perform(asUser(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                .content(createListingBody(seller.getUserId(), absentBuildingId)), seller));

        // Assert
        result.andExpect(status().isNotFound());
    }

    //Проверяет: создание записи при конфликте или повторной записи.
    @Test
    void create_shouldReturnConflict_whenHouseAlreadyHasListing() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Building building = persistBuilding();
        Listing existingHouse = persistListing(seller, building, ListingStatusType.DRAFT, "existing house");
        existingHouse.setPropertyType(PropertyType.HOUSE);
        inTransaction(() -> listingDao.update(existingHouse));
        String body = createHouseListingBody(building.getBuildingId(), "кв. 5");

        // Act
        var result = mockMvc.perform(asUser(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                .content(body), seller));

        // Assert
        result.andExpect(status().isConflict());
    }

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldClearAddressDetails_whenPropertyTypeIsHouse() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Building building = persistBuilding();
        String body = createHouseListingBody(building.getBuildingId(), "кв. 5");

        // Act
        var result = mockMvc.perform(asUser(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                .content(body), seller));

        // Assert
        result.andExpect(status().isCreated()).andExpect(jsonPath("$.addressDetails").value(org.hamcrest.Matchers.nullValue()));
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAll_shouldReturnPublicPageWithoutAuthentication_whenListingsExist() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Building building = persistBuilding();
        persistListing(seller, building, ListingStatusType.ACTIVE);

        // Act
        var result = mockMvc.perform(get("/api/listings").param("page", "0").param("size", "10"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").isNumber())
                .andExpect(jsonPath("$.totalPages").isNumber());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAll_shouldFilterByPropertyType_whenParamProvided() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE, "apartment listing");
        Listing house = persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE, "house listing");
        house.setPropertyType(PropertyType.HOUSE);
        inTransaction(() -> listingDao.update(house));

        // Act
        var result = mockMvc.perform(get("/api/listings").param("propertyType", "HOUSE"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].listingId").value(house.getListingId().toString()));
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAll_shouldFilterByParkingAndElevator_whenBuildingHasBothValues() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Building matchingBuilding = persistBuilding();
        matchingBuilding.setParking(ParkingType.UNDERGROUND);
        matchingBuilding.setElevator(ElevatorType.PASSENGER);
        inTransaction(() -> buildingDao.update(matchingBuilding));
        Listing matchingListing = persistListing(seller, matchingBuilding, ListingStatusType.ACTIVE, "underground parking");
        persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE, "no parking");

        // Act
        var result = mockMvc.perform(get("/api/listings")
                .param("parking", "UNDERGROUND")
                .param("elevator", "PASSENGER"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].listingId").value(matchingListing.getListingId().toString()));
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAll_shouldSortByPriceAsc_whenRequested() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Listing higherPriced = persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE, "higher-priced listing");
        Listing lowerPriced = persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE, "lower-priced listing");
        higherPriced.setPrice(new java.math.BigDecimal("200000"));
        lowerPriced.setPrice(new java.math.BigDecimal("100000"));
        inTransaction(() -> {
            listingDao.update(higherPriced);
            listingDao.update(lowerPriced);
            return null;
        });

        // Act
        var result = mockMvc.perform(get("/api/listings").param("sortBy", "price_asc"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].listingId").value(lowerPriced.getListingId().toString()))
                .andExpect(jsonPath("$.content[1].listingId").value(higherPriced.getListingId().toString()));
    }

    //Проверяет: получение или поиск данных с некорректными данными отклоняется.
    @Test
    void getAll_shouldReturnBadRequest_whenPageSizeIsInvalid() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api/listings").param("size", "0"));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getByOwner_shouldReturnAllOwnerListings_whenActorIsOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Building building = persistBuilding();
        persistListing(owner, building, ListingStatusType.DRAFT);
        persistListing(owner, building, ListingStatusType.ACTIVE);

        // Act
        var result = mockMvc.perform(asUser(get("/api/listings/owner/{ownerId}", owner.getUserId())
                .param("page", "0").param("size", "10"), owner));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void getByOwner_shouldReturnForbidden_whenActorRequestsAnotherOwnersListings() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/listings/owner/{ownerId}", owner.getUserId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void getByOwner_shouldReturnForbidden_whenActorIsAnonymous() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(get("/api/listings/owner/{ownerId}", owner.getUserId()));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: получение или поиск данных с некорректными данными отклоняется.
    @Test
    void getByOwner_shouldReturnBadRequest_whenPageSizeIsInvalid() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/listings/owner/{ownerId}", owner.getUserId())
                .param("size", "0"), owner));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void read_shouldReturnActiveListingWithoutAuthentication_whenListingIsPublic() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Listing listing = persistListing(seller, persistBuilding(), ListingStatusType.ACTIVE);

        // Act
        var result = mockMvc.perform(get("/api/listings/{id}", listing.getListingId()));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.listingId").value(listing.getListingId().toString()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void read_shouldReturnForbiddenWithoutAuthentication_whenListingIsDraft() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Listing listing = persistListing(seller, persistBuilding(), ListingStatusType.DRAFT);

        // Act
        var result = mockMvc.perform(get("/api/listings/{id}", listing.getListingId()));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void read_shouldAllowOwnerToReadDraftListing_whenAuthenticated() throws Exception {
        // Arrange
        User seller = persistUser(RoleType.USER);
        Listing listing = persistListing(seller, persistBuilding(), ListingStatusType.DRAFT);

        // Act
        var result = mockMvc.perform(asUser(get("/api/listings/{id}", listing.getListingId()), seller));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void read_shouldReturnForbidden_whenListingDoesNotExistAndNoOwnerCanBeResolved() throws Exception {
        // Arrange
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000211");

        // Act
        var result = mockMvc.perform(get("/api/listings/{id}", absentId));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: получение или поиск данных с некорректными данными отклоняется.
    @Test
    void read_shouldReturnBadRequest_whenListingIdIsNotUuid() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api/listings/not-a-uuid"));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void changeStatus_shouldMoveOwnersDraftToModeration_whenTransitionIsAllowed() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.DRAFT);
        String body = "{\"status\":\"MODERATION\"}";

        // Act
        var result = mockMvc.perform(asUser(patch("/api/listings/{id}/status", listing.getListingId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MODERATION"));
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void changeStatus_shouldReturnForbidden_whenRegularUserIsNotListingOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.DRAFT);

        // Act
        var result = mockMvc.perform(asUser(patch("/api/listings/{id}/status", listing.getListingId())
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"MODERATION\"}"), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void changeStatus_shouldReturnNotFound_whenAdminTargetsMissingListing() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000212");

        // Act
        var result = mockMvc.perform(asUser(patch("/api/listings/{id}/status", absentId)
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ACTIVE\"}"), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void changeStatus_shouldReturnUnprocessableEntity_whenStatusIsMissing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.DRAFT);

        // Act
        var result = mockMvc.perform(asUser(patch("/api/listings/{id}/status", listing.getListingId())
                .contentType(MediaType.APPLICATION_JSON).content("{}"), owner));

        // Assert
        result.andExpect(status().isUnprocessableEntity());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void changeStatus_shouldActivateListing_whenAdminApprovesModeration() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User admin = persistUser(RoleType.ADMIN);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.MODERATION);

        // Act
        var result = mockMvc.perform(asUser(patch("/api/listings/{id}/status", listing.getListingId())
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ACTIVE\"}"), admin));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void changeStatus_shouldReturnBadRequest_whenBlockingReasonIsMissing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User admin = persistUser(RoleType.ADMIN);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);

        // Act
        var result = mockMvc.perform(asUser(patch("/api/listings/{id}/status", listing.getListingId())
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"BLOCKED\"}"), admin));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет: получение или поиск данных с некорректными данными отклоняется.
    @Test
    void getAll_shouldReturnBadRequest_whenMinimumPriceExceedsMaximum() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api/listings").param("minPrice", "20000").param("maxPrice", "10000"));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldUpdateOwnersListing_whenBodyIsValid() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.DRAFT);
        String body = "{\"title\":\"Обновлённое объявление\"}";

        // Act
        var result = mockMvc.perform(asUser(put("/api/listings/{id}", listing.getListingId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Обновлённое объявление"));
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void update_shouldReturnForbidden_whenActorDoesNotOwnListing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.DRAFT);

        // Act
        var result = mockMvc.perform(asUser(put("/api/listings/{id}", listing.getListingId())
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Чужое объявление\"}"), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния с некорректными данными отклоняется.
    @Test
    void update_shouldReturnBadRequest_whenPriceCannotBeParsed() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.DRAFT);

        // Act
        var result = mockMvc.perform(asUser(put("/api/listings/{id}", listing.getListingId())
                .contentType(MediaType.APPLICATION_JSON).content("{\"price\":\"not-a-price\"}"), owner));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет: удаление записи с успешным пустым ответом.
    @Test
    void delete_shouldReturnNoContent_whenActorIsOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/listings/{id}", listing.getListingId()), owner));

        // Assert
        result.andExpect(status().isNoContent());
        DeletionState state = inTransaction(() -> {
            Object[] row = (Object[]) entityManager.createNativeQuery(
                            "SELECT status_id, deleted_at FROM listings WHERE listing_id = :listingId")
                    .setParameter("listingId", listing.getListingId())
                    .getSingleResult();
            return new DeletionState(((Number) row[0]).longValue(), row[1] != null);
        });
        assertEquals(new DeletionState(4L, true), state);
    }

    //Проверяет: удаление записи запрещено без соответствующих прав.
    @Test
    void delete_shouldReturnForbidden_whenActorDoesNotOwnListing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Listing listing = persistListing(owner, persistBuilding(), ListingStatusType.ACTIVE);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/listings/{id}", listing.getListingId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: удаление записи при отсутствии записи, ожидается 404.
    @Test
    void delete_shouldReturnNotFound_whenAdminTargetsMissingListing() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000214");

        // Act
        var result = mockMvc.perform(asUser(delete("/api/listings/{id}", absentId), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    private static String createListingBody(UUID sellerId, UUID buildingId) {
        return """
                {"sellerId":"%s","buildingId":"%s","title":"listing draft","price":10000,"isPrimaryMarket":false,"isRent":false,"totalArea":45.0,"renovation":"NONE","propertyType":"APARTMENT"}
                """.formatted(sellerId, buildingId);
    }

    private static String createHouseListingBody(UUID buildingId, String addressDetails) {
        return """
                {"buildingId":"%s","title":"House listing","description":"House for sale","price":2500000,"isPrimaryMarket":false,"isRent":false,"totalArea":120.0,"addressDetails":"%s","renovation":"NONE","propertyType":"HOUSE","numberOfRooms":3}
                """.formatted(buildingId, addressDetails);
    }

    private record DeletionState(long statusId, boolean hasDeletedAt) { }
}
