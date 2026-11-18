package io.github.maxim.controller;

import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет пользователей.
class UserControllerContextTest extends AbstractControllerIntegrationTest {

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void readAll_shouldReturnPagedUsers_whenActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);

        // Act
        var result = mockMvc.perform(asUser(get("/api/users").param("page", "0").param("size", "10"), admin));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    //Проверяет: получение или поиск данных отклоняется без верной аутентификации.
    @Test
    void readAll_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api/users"));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void readAll_shouldReturnForbidden_whenActorIsRegularUser() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/users"), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void read_shouldReturnPrivateProfile_whenActorReadsOwnId() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/users/{id}", actor.getUserId()), actor));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(actor.getEmail()));
    }

    //Проверяет: получение или поиск данных отклоняется без верной аутентификации.
    @Test
    void read_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(get("/api/users/{id}", owner.getUserId()));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void read_shouldReturnForbidden_whenActorRequestsAnotherUsersPrivateProfile() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/users/{id}", owner.getUserId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: получение или поиск данных с некорректными данными отклоняется.
    @Test
    void read_shouldReturnBadRequest_whenIdIsNotUuid() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(get("/api/users/not-a-uuid"), actor));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void readPublic_shouldReturnPublicFieldsWithoutAuthentication_whenUserExists() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        owner.setAvatarUrl("https://images.example/ivan.png");
        inTransaction(() -> userDao.update(owner));

        // Act
        var result = mockMvc.perform(get("/api/users/{id}/public", owner.getUserId()));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value(owner.getLogin()))
                .andExpect(jsonPath("$.avatarUrl").value("https://images.example/ivan.png"))
                .andExpect(jsonPath("$.email").doesNotExist());
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void readPublic_shouldReturnNotFound_whenUserDoesNotExist() throws Exception {
        // Arrange
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000199");

        // Act
        var result = mockMvc.perform(get("/api/users/{id}/public", absentId));

        // Assert
        result.andExpect(status().isNotFound());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldUpdateOwnProfile_whenBodyIsValid() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        String body = """
                {"firstName":"Иван","lastName":"Смирнов","email":"%s","login":"%s"}
                """.formatted(owner.getEmail(), owner.getLogin());

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Иван"));
    }

    //Проверяет: изменение данных или состояния отклоняется без верной аутентификации.
    @Test
    void update_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        String body = validUpdateBody(owner);

        // Act
        var result = mockMvc.perform(put("/api/users/{id}", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void update_shouldReturnForbidden_whenActorRequestsAnotherUsersProfile() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(validUpdateBody(owner)), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void update_shouldReturnUnprocessableEntity_whenRequiredFieldsAreMissing() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        String body = "{\"firstName\":\"I\",\"lastName\":\"P\",\"email\":\"invalid\"}";

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isUnprocessableEntity());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void delete_shouldDeleteOwnAccount_whenActorIsOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/users/{id}", owner.getUserId()), owner));

        // Assert
        result.andExpect(status().isOk());
    }

    //Проверяет: удаление записи отклоняется без верной аутентификации.
    @Test
    void delete_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(delete("/api/users/{id}", owner.getUserId()));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: удаление записи запрещено без соответствующих прав.
    @Test
    void delete_shouldReturnForbidden_whenRegularUserTargetsAnotherAccount() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        User owner = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(delete("/api/users/{id}", owner.getUserId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: удаление записи при отсутствии записи, ожидается 404.
    @Test
    void delete_shouldReturnNotFound_whenAdminTargetsMissingAccount() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000198");

        // Act
        var result = mockMvc.perform(asUser(delete("/api/users/{id}", absentId), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void block_shouldReturnOk_whenActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        User target = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/block", target.getUserId()), admin));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(true));
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void block_shouldReturnForbidden_whenActorIsNotAdmin() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        User target = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/block", target.getUserId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void block_shouldReturnNotFound_whenAdminTargetsMissingUser() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000197");

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/block", absentId), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void unblock_shouldReturnOk_whenActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        User target = persistUser(RoleType.USER);
        target.setBlocked(true);
        inTransaction(() -> userDao.update(target));

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/unblock", target.getUserId()), admin));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(false));
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void unblock_shouldReturnForbidden_whenActorIsNotAdmin() throws Exception {
        // Arrange
        User actor = persistUser(RoleType.USER);
        User target = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/unblock", target.getUserId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void unblock_shouldReturnNotFound_whenAdminTargetsMissingUser() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000196");

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/unblock", absentId), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    private String validUpdateBody(User user) {
        return """
                {"firstName":"Иван","lastName":"Петров","email":"%s","login":"%s"}
                """.formatted(user.getEmail(), user.getLogin());
    }
}
