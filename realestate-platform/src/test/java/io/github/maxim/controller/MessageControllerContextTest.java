package io.github.maxim.controller;

import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Message;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Класс тестов: проверяет сообщений.
class MessageControllerContextTest extends AbstractControllerIntegrationTest {

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldUseAuthenticatedParticipantAsSender_whenMessageIsValid() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        String body = "{\"dialogId\":\"%s\",\"senderId\":\"00000000-0000-0000-0000-000000000999\",\"encryptedText\":\"Привет\"}"
                .formatted(dialog.getDialogId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                .content(body), buyer));

        // Assert
        result.andExpect(status().isCreated()).andExpect(jsonPath("$.senderId").value(buyer.getUserId().toString()))
                .andExpect(jsonPath("$.encryptedText").value("Привет"));
    }

    //Проверяет: создание записи отклоняется без верной аутентификации.
    @Test
    void create_shouldReturnUnauthorized_whenActorIsAnonymous() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        String body = "{\"dialogId\":\"%s\",\"encryptedText\":\"Привет\"}".formatted(dialog.getDialogId());

        // Act
        var result = mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON).content(body));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldReturnUnprocessableEntity_whenMessageTextIsMissing() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                .content("{\"dialogId\":\"%s\"}".formatted(dialog.getDialogId())), buyer));

        // Assert
        result.andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    //Проверяет: создание записи запрещено без соответствующих прав.
    @Test
    void create_shouldReturnForbidden_whenActorIsNotDialogParticipant() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        String body = "{\"dialogId\":\"%s\",\"encryptedText\":\"Привет\"}".formatted(dialog.getDialogId());

        // Act
        var result = mockMvc.perform(asUser(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                .content(body), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void read_shouldReturnMessageAndMarkItRead_whenActorIsDialogParticipant() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        Message message = persistMessage(dialog, buyer, LocalDateTime.now());

        // Act
        var result = mockMvc.perform(asUser(get("/api/messages/{id}", message.getMessageId()), buyer));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.messageId").value(message.getMessageId().toString()))
                .andExpect(jsonPath("$.isRead").value(true));
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void read_shouldReturnForbidden_whenActorIsNotDialogParticipant() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        Message message = persistMessage(dialog, buyer, LocalDateTime.now());

        // Act
        var result = mockMvc.perform(asUser(get("/api/messages/{id}", message.getMessageId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void readByDialog_shouldReturnPagedMessages_whenActorIsParticipant() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        persistMessage(dialog, buyer, LocalDateTime.now());

        // Act
        var result = mockMvc.perform(asUser(get("/api/messages/dialogs/{dialogId}", dialog.getDialogId())
                .param("page", "0").param("size", "5"), buyer));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0)).andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(1)).andExpect(jsonPath("$.totalPages").value(1));
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void readByDialog_shouldReturnForbidden_whenActorIsNotParticipant() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(get("/api/messages/dialogs/{dialogId}", dialog.getDialogId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: получение или поиск данных с некорректными данными отклоняется.
    @Test
    void readByDialog_shouldReturnBadRequest_whenPageIsNegative() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);

        // Act
        var result = mockMvc.perform(asUser(get("/api/messages/dialogs/{dialogId}", dialog.getDialogId())
                .param("page", "-1"), buyer));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldEditMessageWithin24Hours_whenActorIsSender() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        Message message = persistMessage(dialog, buyer, LocalDateTime.now());

        // Act
        var result = mockMvc.perform(asUser(put("/api/messages/{id}", message.getMessageId())
                .contentType(MediaType.APPLICATION_JSON).content("{\"encryptedText\":\"Изменённый текст\"}"), buyer));

        // Assert
        result.andExpect(status().isOk()).andExpect(jsonPath("$.encryptedText").value("Изменённый текст"));
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void update_shouldReturnForbidden_whenMessageIsOlderThan24Hours() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        Message message = persistMessage(dialog, buyer, LocalDateTime.now().minusDays(2));

        // Act
        var result = mockMvc.perform(asUser(put("/api/messages/{id}", message.getMessageId())
                .contentType(MediaType.APPLICATION_JSON).content("{\"encryptedText\":\"Изменённый текст\"}"), buyer));

        // Assert
        result.andExpect(status().isForbidden());
    }

    //Проверяет: изменение данных или состояния с некорректными данными отклоняется.
    @Test
    void update_shouldReturnBadRequest_whenTextIsBlank() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        Message message = persistMessage(dialog, buyer, LocalDateTime.now());

        // Act
        var result = mockMvc.perform(asUser(put("/api/messages/{id}", message.getMessageId())
                .contentType(MediaType.APPLICATION_JSON).content("{\"encryptedText\":\" \"}"), buyer));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void delete_shouldDeleteMessage_whenActorIsSender() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        Message message = persistMessage(dialog, buyer, LocalDateTime.now());

        // Act
        var result = mockMvc.perform(asUser(delete("/api/messages/{id}", message.getMessageId()), buyer));

        // Assert
        result.andExpect(status().isNoContent());
    }

    //Проверяет: удаление записи запрещено без соответствующих прав.
    @Test
    void delete_shouldReturnForbidden_whenActorIsNotSender() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);
        User actor = persistUser(RoleType.USER);
        Dialog dialog = persistDialog(buyer, null, null);
        Message message = persistMessage(dialog, buyer, LocalDateTime.now());

        // Act
        var result = mockMvc.perform(asUser(delete("/api/messages/{id}", message.getMessageId()), actor));

        // Assert
        result.andExpect(status().isForbidden());
    }

    private Message persistMessage(Dialog dialog, User sender, LocalDateTime sentAt) {
        Message message = new Message();
        message.setDialog(dialog);
        message.setSender(sender);
        message.setEncryptedText("Сообщение из тестовой фикстуры");
        message.setIsRead(false);
        message.setSentAt(sentAt);
        return inTransaction(() -> messageDao.save(message));
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldReturnUnprocessableEntity_whenDialogIdIsMissing() throws Exception {
        // Arrange
        User buyer = persistUser(RoleType.USER);

        // Act
        var result = mockMvc.perform(asUser(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                .content("{\"encryptedText\":\"Привет\"}"), buyer));

        // Assert
        result.andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }
}
