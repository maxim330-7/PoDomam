package io.github.maxim.controller;

import io.github.maxim.entity.User;
import io.github.maxim.entity.UserModerationLog;
import io.github.maxim.enums.RoleType;
import io.github.maxim.enums.UserEventType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет журнала модерации.
class UserModerationLogControllerContextTest extends AbstractControllerIntegrationTest {

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void readAll_shouldReturnLogs_whenActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        User target = persistUser(RoleType.USER);
        UserModerationLog log = persistLog(target, admin);

        // Act
        var result = mockMvc.perform(asUser(get("/api/user-moderation-logs"), admin));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].logId").value(log.getLogId().toString()))
                .andExpect(jsonPath("$[0].eventType").value("BLOCKED"));
    }

    //Проверяет: получение или поиск данных отклоняется без верной аутентификации.
    @Test
    void readAll_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        // Act
        var result = mockMvc.perform(get("/api/user-moderation-logs"));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void readAll_shouldReturnForbidden_whenActorIsModerator() throws Exception {
        // Arrange
        User moderator = persistUser(RoleType.MODERATOR);

        // Act
        var result = mockMvc.perform(asUser(get("/api/user-moderation-logs"), moderator));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void read_shouldReturnLog_whenActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        User target = persistUser(RoleType.USER);
        UserModerationLog log = persistLog(target, admin);

        // Act
        var result = mockMvc.perform(asUser(get("/api/user-moderation-logs/{id}", log.getLogId()), admin));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.targetUser").value(target.getUserId().toString()));
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void read_shouldReturnNotFound_whenLogDoesNotExistAndActorIsAdmin() throws Exception {
        // Arrange
        User admin = persistUser(RoleType.ADMIN);
        UUID absentId = UUID.fromString("00000000-0000-0000-0000-000000000801");

        // Act
        var result = mockMvc.perform(asUser(get("/api/user-moderation-logs/{id}", absentId), admin));

        // Assert
        result.andExpect(status().isNotFound());
    }

    private UserModerationLog persistLog(User target, User admin) {
        UserModerationLog log = new UserModerationLog();
        log.setTargetUser(target);
        log.setPerformedBy(admin);
        log.setEventType(UserEventType.BLOCKED);
        log.setEventAt(LocalDateTime.now());
        log.setDescription("Пользователь заблокирован администратором");
        return inTransaction(() -> moderationLogDao.save(log));
    }
}
