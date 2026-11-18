package io.github.maxim.controller;

import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет пользователей.
class UserPasswordChangeContextTest extends AbstractControllerIntegrationTest {
    @Autowired
    private PasswordEncoder passwordEncoder;

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void changePassword_shouldUpdatePasswordHash_whenOwnerProvidesCurrentPassword() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        owner.setPasswordHash(passwordEncoder.encode("old-password-1"));
        inTransaction(() -> userDao.update(owner));
        String body = """
                {"currentPassword":"old-password-1","newPassword":"new-password-2","confirmPassword":"new-password-2"}
                """;

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/password", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isNoContent());
        User reloaded = inTransaction(() -> userDao.find(owner.getUserId()));
        assertTrue(passwordEncoder.matches("new-password-2", reloaded.getPasswordHash()));
    }

    //Проверяет: изменение данных или состояния отклоняется без верной аутентификации.
    @Test
    void changePassword_shouldReturnUnauthorized_whenCurrentPasswordIsWrong() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        owner.setPasswordHash(passwordEncoder.encode("old-password-1"));
        inTransaction(() -> userDao.update(owner));
        String body = """
                {"currentPassword":"wrong-password","newPassword":"new-password-2","confirmPassword":"new-password-2"}
                """;

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/password", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"));
    }

    //Проверяет: изменение данных или состояния с некорректными данными отклоняется.
    @Test
    void changePassword_shouldReturnBadRequest_whenConfirmationDoesNotMatch() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        owner.setPasswordHash(passwordEncoder.encode("old-password-1"));
        inTransaction(() -> userDao.update(owner));
        String body = """
                {"currentPassword":"old-password-1","newPassword":"new-password-2","confirmPassword":"different"}
                """;

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/password", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет: изменение данных или состояния с некорректными данными отклоняется.
    @Test
    void changePassword_shouldReturnBadRequest_whenNewPasswordMatchesCurrentPassword() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        owner.setPasswordHash(passwordEncoder.encode("same-password"));
        inTransaction(() -> userDao.update(owner));
        String body = """
                {"currentPassword":"same-password","newPassword":"same-password","confirmPassword":"same-password"}
                """;

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/password", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void changePassword_shouldReturnForbidden_whenActorIsNotOwner() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        String body = """
                {"currentPassword":"old-password-1","newPassword":"new-password-2","confirmPassword":"new-password-2"}
                """;

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/password", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния отклоняется без верной аутентификации.
    @Test
    void changePassword_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        String body = """
                {"currentPassword":"old-password-1","newPassword":"new-password-2","confirmPassword":"new-password-2"}
                """;

        // Act
        var result = mockMvc.perform(put("/api/users/{id}/password", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: изменение данных или состояния с некорректными данными отклоняется.
    @Test
    void changePassword_shouldReturnUnprocessableEntity_whenPasswordFieldsAreInvalid() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        String body = """
                {"currentPassword":"","newPassword":"short","confirmPassword":""}
                """;

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/password", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void changePassword_shouldReturnForbidden_whenOwnerAccountIsDeleted() throws Exception {
        // Arrange
        User owner = persistUser(RoleType.USER);
        owner.setDeletedAt(LocalDateTime.now());
        inTransaction(() -> userDao.update(owner));
        String body = """
                {"currentPassword":"old-password-1","newPassword":"new-password-2","confirmPassword":"new-password-2"}
                """;

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/password", owner.getUserId())
                .contentType(MediaType.APPLICATION_JSON).content(body), owner));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void changePassword_shouldReturnForbidden_whenTargetIsNotCurrentUser() throws Exception {
        // Arrange
        User administrator = persistUser(RoleType.ADMIN);
        UUID missingId = UUID.fromString("00000000-0000-0000-0000-000000000999");
        String body = """
                {"currentPassword":"old-password-1","newPassword":"new-password-2","confirmPassword":"new-password-2"}
                """;

        // Act
        var result = mockMvc.perform(asUser(put("/api/users/{id}/password", missingId)
                .contentType(MediaType.APPLICATION_JSON).content(body), administrator));

        // Assert
        result.andExpect(status().isForbidden());
    }
}
