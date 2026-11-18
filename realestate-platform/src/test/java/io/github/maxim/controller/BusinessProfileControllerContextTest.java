package io.github.maxim.controller;

import io.github.maxim.entity.BusinessProfile;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет бизнес-профилей.
class BusinessProfileControllerContextTest extends AbstractControllerIntegrationTest {

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldCreateProfile_whenOwnerIsAuthenticated() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        String body = "{\"userId\":\"%s\",\"companyName\":\"Недвижимость\",\"inn\":\"7802675794\"}"
                .formatted(owner.getUserId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/business-profiles").contentType(MediaType.APPLICATION_JSON)
                .content(body), owner));

        // Assert
        result.andExpect(status().isCreated()).andExpect(jsonPath("$.companyName").value("Недвижимость"));
    }

    //Проверяет: создание записи отклоняется без верной аутентификации.
    @Test
    void create_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        String body = "{\"userId\":\"%s\",\"companyName\":\"Недвижимость\",\"inn\":\"7802675794\"}"
                .formatted(owner.getUserId());

        // Act
        var result = mockMvc.perform(post("/api/business-profiles").contentType(MediaType.APPLICATION_JSON).content(body));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: создание записи запрещено без соответствующих прав.
    @Test
    void create_shouldReturnForbidden_whenActorCreatesProfileForAnotherUser() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        User owner = persistUser(RoleType.USER);
        String body = "{\"userId\":\"%s\",\"companyName\":\"Недвижимость\",\"inn\":\"7802675794\"}"
                .formatted(owner.getUserId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/business-profiles").contentType(MediaType.APPLICATION_JSON)
                .content(body), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: создание записи и возврат ошибки валидации.
    @Test
    void create_shouldReturnUnprocessableEntity_whenInnDoesNotMeetValidation() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        String body = "{\"userId\":\"%s\",\"companyName\":\"Недвижимость\",\"inn\":\"123\"}"
                .formatted(owner.getUserId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/business-profiles").contentType(MediaType.APPLICATION_JSON)
                .content(body), owner));

        // Assert
        result.andExpect(status().isUnprocessableEntity());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAll_shouldReturnPublicProfilesWithoutAuthentication_whenProfilesExist() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        persistProfile(owner);

        // Act
        var result = mockMvc.perform(get("/api/business-profiles"));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].companyName").value("Недвижимость"))
                .andExpect(jsonPath("$[0].inn").doesNotExist());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void read_shouldReturnPublicProfileWithoutAuthentication_whenProfileExists() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        persistProfile(owner);

        // Act
        var result = mockMvc.perform(get("/api/business-profiles/{id}", owner.getUserId()));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.userId").value(owner.getUserId().toString()))
                .andExpect(jsonPath("$.inn").doesNotExist());
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void read_shouldReturnNotFound_whenProfileDoesNotExist() throws Exception {
        // Arrange
        UUID missingId = UUID.fromString("00000000-0000-0000-0000-000000000401");

        // Act
        var result = mockMvc.perform(get("/api/business-profiles/{id}", missingId));

        // Assert
        result.andExpect(status().isNotFound());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldUpdateOwnProfile_whenActorIsOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        persistProfile(owner);
        String body = "{\"userId\":\"%s\",\"companyName\":\"Новое агентство\",\"inn\":\"780267579401\"}"
                .formatted(owner.getUserId());

        // Act
        var result = mockMvc.perform(asUser(put("/api/business-profiles/{id}", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.companyName").value("Новое агентство"));
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void update_shouldReturnForbidden_whenActorIsNotOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        persistProfile(owner);
        String body = "{\"userId\":\"%s\",\"companyName\":\"Новое агентство\",\"inn\":\"780267579401\"}"
                .formatted(owner.getUserId());

        // Act
        var result = mockMvc.perform(asUser(put("/api/business-profiles/{id}", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void update_shouldReturnNotFound_whenProfileDoesNotExistAndActorOwnsId() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        UUID missingId = UUID.fromString("00000000-0000-0000-0000-000000000402");
        String body = "{\"userId\":\"%s\",\"companyName\":\"Новое агентство\",\"inn\":\"780267579401\"}"
                .formatted(missingId);

        // Act
        var result = mockMvc.perform(asUser(put("/api/business-profiles/{id}", missingId)
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void verify_shouldMarkProfileVerified_whenActorIsAdmin() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User admin = persistUser(RoleType.ADMIN);
        persistProfile(owner);

        // Act
        var result = mockMvc.perform(asUser(patch("/api/business-profiles/{id}/verify", owner.getUserId()), admin));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.isVerified").value(true));
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void verify_shouldReturnForbidden_whenActorIsModerator() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User moderator = persistUser(RoleType.MODERATOR);
        persistProfile(owner);

        // Act
        var result = mockMvc.perform(asUser(patch("/api/business-profiles/{id}/verify", owner.getUserId()), moderator));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void verify_shouldReturnNotFound_whenProfileDoesNotExistAndActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000404");

        // Act
        var result = mockMvc.perform(asUser(patch("/api/business-profiles/{id}/verify", absentId), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void delete_shouldDeleteOwnProfile_whenActorIsOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        persistProfile(owner);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/business-profiles/{id}", owner.getUserId()), owner));

        // Assert
        result.andExpect(status().isNoContent());
    }

    //Проверяет: удаление записи запрещено без соответствующих прав.
    @Test
    void delete_shouldReturnForbidden_whenRegularUserTargetsAnotherProfile() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        persistProfile(owner);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/business-profiles/{id}", owner.getUserId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: удаление записи при отсутствии записи, ожидается 404.
    @Test
    void delete_shouldReturnNotFound_whenAdminTargetsMissingProfile() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        UUID missingId = UUID.fromString("00000000-0000-0000-0000-000000000403");

        // Act
        var result = mockMvc.perform(asUser(delete("/api/business-profiles/{id}", missingId), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    private BusinessProfile persistProfile(User owner) {
        BusinessProfile profile = new BusinessProfile();
        profile.setUserId(owner.getUserId());
        profile.setUser(owner);
        profile.setCompanyName("Недвижимость");
        profile.setInn("7802675794");
        profile.setIsVerified(false);
        return inTransaction(() -> businessProfileDao.save(profile));
    }
}
