package io.github.maxim.controller;

import io.github.maxim.entity.Building;
import io.github.maxim.entity.User;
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
import static org.junit.jupiter.api.Assertions.assertEquals;

class BuildingControllerContextTest extends AbstractControllerIntegrationTest {

    @Test
    void create_shouldReturnCreatedBuilding_whenActorIsAuthenticatedAndBodyIsValid() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(post("/api/buildings")
                .contentType(MediaType.APPLICATION_JSON).content(validBuildingBody()), actor));

        // Assert
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.street").value("Тверская"));
    }

    @Test
    void create_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(post("/api/buildings")
                .contentType(MediaType.APPLICATION_JSON).content(validBuildingBody()));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    @Test
    void create_shouldReturnUnprocessableEntity_whenRequiredFieldsAreMissing() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        String invalidBody = "{\"street\":\"Тверская\"}";

        // Act
        var result = mockMvc.perform(asUser(post("/api/buildings")
                .contentType(MediaType.APPLICATION_JSON).content(invalidBody), actor));

        // Assert
        result.andExpect(status().isUnprocessableEntity());
    }

    @Test
    void getAll_shouldReturnPageWithoutAuthentication_whenBuildingsExist() throws Exception {
        // Arrange
        persistBuilding();

        // Act
        var result = mockMvc.perform(get("/api/buildings").param("page", "0").param("size", "10"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getAll_shouldFilterByStreet_whenStreetParamProvided() throws Exception {
        // Arrange
        persistBuilding();
        persistBuilding("Россия", "Московская область", "Москва", "Ленина", "10");

        // Act
        var result = mockMvc.perform(get("/api/buildings").param("street", "твер"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].street").value("Тверская"));
    }

    @Test
    void create_shouldReturnExistingBuilding_whenAddressMatchesIgnoringCaseAndWhitespace() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        Building existing = persistBuilding();
        String duplicateBody = validBuildingBody().replace("Россия", " Россия ")
                .replace("Москва", "москва").replace("Тверская", "тверская");

        // Act
        var result = mockMvc.perform(asUser(post("/api/buildings")
                .contentType(MediaType.APPLICATION_JSON).content(duplicateBody), actor));

        // Assert
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.buildingId").value(existing.getBuildingId().toString()));
        assertEquals(1, inTransaction(() -> buildingDao.findAll().size()));
    }

    @Test
    void create_shouldCreateNewBuilding_whenAddressDiffers() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        persistBuilding();
        String differentAddressBody = validBuildingBody().replace("Тверская", "Ленина")
                .replace("12", "10");

        // Act
        var result = mockMvc.perform(asUser(post("/api/buildings")
                .contentType(MediaType.APPLICATION_JSON).content(differentAddressBody), actor));

        // Assert
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.street").value("Ленина"));
        assertEquals(2, inTransaction(() -> buildingDao.findAll().size()));
    }

    @Test
    void read_shouldReturnBuilding_whenIdExists() throws Exception {
        // Arrange
        Building building = persistBuilding();

        // Act
        var result = mockMvc.perform(get("/api/buildings/{id}", building.getBuildingId()));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.street").value("Тверская"));
    }

    @Test
    void read_shouldReturnNotFound_whenIdDoesNotExist() throws Exception {
        // Arrange
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000201");

        // Act
        var result = mockMvc.perform(get("/api/buildings/{id}", absentId));

        // Assert
        result.andExpect(status().isNotFound());
    }

    @Test
    void update_shouldChangeBuilding_whenActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        Building building = persistBuilding();

        // Act
        var result = mockMvc.perform(asUser(put("/api/buildings/{id}", building.getBuildingId())
                .contentType(MediaType.APPLICATION_JSON).content(validBuildingBody()), admin));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.street").value("Тверская"));
    }

    @Test
    void update_shouldReturnForbidden_whenActorIsRegularUser() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        Building building = persistBuilding();

        // Act
        var result = mockMvc.perform(asUser(put("/api/buildings/{id}", building.getBuildingId())
                .contentType(MediaType.APPLICATION_JSON).content(validBuildingBody()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void update_shouldReturnNotFound_whenBuildingDoesNotExist() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000202");

        // Act
        var result = mockMvc.perform(asUser(put("/api/buildings/{id}", absentId)
                .contentType(MediaType.APPLICATION_JSON).content(validBuildingBody()), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    @Test
    void delete_shouldReturnNoContent_whenActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        Building building = persistBuilding();

        // Act
        var result = mockMvc.perform(asUser(delete("/api/buildings/{id}", building.getBuildingId()), admin));

        // Assert
        result.andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturnForbidden_whenActorIsNotAdmin() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        Building building = persistBuilding();

        // Act
        var result = mockMvc.perform(asUser(delete("/api/buildings/{id}", building.getBuildingId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    void delete_shouldReturnNotFound_whenAdminTargetsMissingBuilding() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000203");

        // Act
        var result = mockMvc.perform(asUser(delete("/api/buildings/{id}", absentId), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    private static String validBuildingBody() {
        return """
                {"wallMaterial":"BRICK","floorsTotal":9,"country":"Россия","region":"Московская область","locality":"Москва","street":"Тверская","houseNumber":"12","elevator":"NONE","parking":"NONE"}
                """;
    }

    private Building persistBuilding(String country, String region, String locality, String street,
                                    String houseNumber) {
        return inTransaction(() -> {
            Building building = new Building();
            building.setWallMaterial(io.github.maxim.enums.WallMaterialType.BRICK);
            building.setFloorsTotal(9);
            building.setCountry(country);
            building.setRegion(region);
            building.setLocality(locality);
            building.setStreet(street);
            building.setHouseNumber(houseNumber);
            building.setElevator(io.github.maxim.enums.ElevatorType.NONE);
            building.setParking(io.github.maxim.enums.ParkingType.NONE);
            building.setCreatedAt(java.time.LocalDateTime.now());
            return buildingDao.save(building);
        });
    }
}
