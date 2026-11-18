package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.dto.UpdateMessageDto;
import io.github.maxim.dto.mapper.MessageMapper;
import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Message;
import io.github.maxim.entity.User;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.MessageRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.security.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
//Класс тестов: проверяет сообщений.
class MessageServiceImplTest {
    private static final String ACTOR_EMAIL = "ivan@example.com";
    private static final UUID DIALOG_ID = UUID.fromString("00000000-0000-0000-0000-000000000101");
    private static final UUID MESSAGE_ID = UUID.fromString("00000000-0000-0000-0000-000000000102");

    @Mock private MessageRepository repository;
    @Mock private GenericDao<Message, UUID> messageDao;
    @Mock private GenericDao<Dialog, UUID> dialogDao;
    @Mock private MessageMapper mapper;
    @Mock private UserRepository userRepository;
    @Mock private Logger logger;
    @Mock private AuthorizationService authorization;
    private MessageServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MessageServiceImpl(
                repository,
                messageDao,
                dialogDao,
                mapper,
                userRepository,
                logger,
                authorization
        );
    }

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldSaveMessageFromAuthenticatedUser_whenDialogCanReceiveMessages() {
        // Arrange
        CreateMessageDto input = createRequest("Сообщение о просмотре квартиры");
        Dialog dialog = new Dialog();
        User sender = user();
        Message entity = new Message();
        MessageDto expected = new MessageDto();
        when(authorization.canSendMessage(DIALOG_ID, ACTOR_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(dialog);
        when(userRepository.findByEmail(ACTOR_EMAIL)).thenReturn(Optional.of(sender));
        when(mapper.toEntity(input)).thenReturn(entity);
        when(messageDao.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        // Act
        MessageDto result = service.create(input, ACTOR_EMAIL);

        // Assert
        assertSame(expected, result);
        verify(messageDao).save(entity);
    }

    //Проверяет: создание записи с некорректными данными отклоняется.
    @Test
    void create_shouldThrowBadRequest_whenRequestIsNull() {
        // Arrange
        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(null, ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(messageDao, never()).save(any());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowBadRequest_whenDialogIdIsMissing() {
        // Arrange
        CreateMessageDto input = createRequest("Текст сообщения");
        input.setDialogId(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input, ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(authorization, never()).canSendMessage(any(), any());
    }

    //Проверяет: создание записи с некорректными данными отклоняется.
    @Test
    void create_shouldThrowBadRequest_whenMessageTextIsBlank() {
        // Arrange
        CreateMessageDto input = createRequest("  ");

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input, ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(messageDao, never()).save(any());
    }

    //Проверяет: создание записи запрещено без соответствующих прав.
    @Test
    void create_shouldThrowForbidden_whenAuthorizationDeniesSending() {
        // Arrange
        CreateMessageDto input = createRequest("Текст сообщения");
        when(authorization.canSendMessage(DIALOG_ID, ACTOR_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input, ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(dialogDao, never()).find(DIALOG_ID);
        verify(messageDao, never()).save(any());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenDialogDoesNotExist() {
        // Arrange
        when(authorization.canSendMessage(DIALOG_ID, ACTOR_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(createRequest("Текст сообщения"), ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(messageDao, never()).save(any());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenSenderCannotBeLoaded() {
        // Arrange
        when(authorization.canSendMessage(DIALOG_ID, ACTOR_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(new Dialog());
        when(userRepository.findByEmail(ACTOR_EMAIL)).thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(createRequest("Текст сообщения"), ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(messageDao, never()).save(any());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getMessage_shouldMarkMessageAsReadAndReturnDto_whenAccessIsAllowed() {
        // Arrange
        Message message = message(LocalDateTime.now());
        MessageDto expected = new MessageDto();
        when(authorization.canReadMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(true);
        when(messageDao.find(MESSAGE_ID)).thenReturn(message);
        when(messageDao.update(message)).thenReturn(message);
        when(mapper.toDto(message)).thenReturn(expected);

        // Act
        MessageDto result = service.getMessage(MESSAGE_ID, ACTOR_EMAIL);

        // Assert
        assertSame(expected, result);
        verify(messageDao).update(message);
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void getMessage_shouldThrowForbidden_whenAccessIsDenied() {
        // Arrange
        when(authorization.canReadMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getMessage(MESSAGE_ID, ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(messageDao, never()).update(any());
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getMessage_shouldThrowNotFound_whenMessageDoesNotExist() {
        // Arrange
        when(authorization.canReadMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(true);
        when(messageDao.find(MESSAGE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getMessage(MESSAGE_ID, ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getMessagesByDialog_shouldReturnPage_whenActorCanReadDialog() {
        // Arrange
        Message message = new Message();
        MessageDto expected = new MessageDto();
        when(authorization.canReadMessagesInDialog(DIALOG_ID, ACTOR_EMAIL)).thenReturn(true);
        when(repository.findByDialogId(DIALOG_ID, 20, 10)).thenReturn(List.of(message));
        when(repository.countByDialogId(DIALOG_ID)).thenReturn(1L);
        when(mapper.toDto(message)).thenReturn(expected);

        // Act
        PageResponse<MessageDto> result = service.getMessagesByDialog(DIALOG_ID, ACTOR_EMAIL, 2, 10);

        // Assert
        assertEquals(List.of(expected), result.getContent());
        verify(repository).findByDialogId(DIALOG_ID, 20, 10);
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void getMessagesByDialog_shouldThrowForbidden_whenActorCannotReadDialog() {
        // Arrange
        when(authorization.canReadMessagesInDialog(DIALOG_ID, ACTOR_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.getMessagesByDialog(DIALOG_ID, ACTOR_EMAIL, 0, 10));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(repository, never()).findByDialogId(any(), any(Integer.class), any(Integer.class));
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldChangeText_whenMessageWasSentWithinLastDay() {
        // Arrange
        Message message = message(LocalDateTime.now());
        UpdateMessageDto input = new UpdateMessageDto("Обновлённый текст", true);
        MessageDto expected = new MessageDto();
        when(authorization.canEditMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(true);
        when(messageDao.find(MESSAGE_ID)).thenReturn(message);
        when(messageDao.update(message)).thenReturn(message);
        when(mapper.toDto(message)).thenReturn(expected);

        // Act
        MessageDto result = service.update(MESSAGE_ID, input, ACTOR_EMAIL);

        // Assert
        assertEquals(new UpdateOutcome(expected, "Обновлённый текст"),
                new UpdateOutcome(result, message.getEncryptedText()));
        verify(messageDao).update(message);
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void update_shouldThrowForbidden_whenMessageWasSentMoreThanOneDayAgo() {
        // Arrange
        when(authorization.canEditMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(true);
        when(messageDao.find(MESSAGE_ID)).thenReturn(message(LocalDateTime.now().minusDays(2)));

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(MESSAGE_ID, new UpdateMessageDto("Изменённый текст", null), ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(messageDao, never()).update(any());
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void update_shouldThrowForbidden_whenMessageHasNoSentAt() {
        // Arrange
        when(authorization.canEditMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(true);
        when(messageDao.find(MESSAGE_ID)).thenReturn(message(null));

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(MESSAGE_ID, new UpdateMessageDto("Изменённый текст", null), ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void update_shouldThrowForbidden_whenAuthorizationDeniesEdit() {
        // Arrange
        when(authorization.canEditMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(MESSAGE_ID, new UpdateMessageDto("Изменённый текст", null), ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(messageDao, never()).find(MESSAGE_ID);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void update_shouldThrowNotFound_whenAuthorizedMessageDoesNotExist() {
        // Arrange
        when(authorization.canEditMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(true);
        when(messageDao.find(MESSAGE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(MESSAGE_ID, new UpdateMessageDto("Изменённый текст", null), ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет: изменение данных или состояния с некорректными данными отклоняется.
    @Test
    void update_shouldThrowBadRequest_whenNewTextIsBlank() {
        // Arrange
        when(authorization.canEditMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(true);
        when(messageDao.find(MESSAGE_ID)).thenReturn(message(LocalDateTime.now()));

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(MESSAGE_ID, new UpdateMessageDto("  ", null), ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(messageDao, never()).update(any());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteMessage_shouldDelete_whenAuthorizationAllows() {
        // Arrange
        when(authorization.canDeleteMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(true);
        when(messageDao.find(MESSAGE_ID)).thenReturn(new Message());

        // Act
        service.deleteMessage(MESSAGE_ID, ACTOR_EMAIL);

        // Assert
        verify(messageDao).delete(MESSAGE_ID);
    }

    //Проверяет: удаление записи запрещено без соответствующих прав.
    @Test
    void deleteMessage_shouldThrowForbidden_whenAuthorizationDenies() {
        // Arrange
        when(authorization.canDeleteMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.deleteMessage(MESSAGE_ID, ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(messageDao, never()).delete(MESSAGE_ID);
    }

    //Проверяет: удаление записи при отсутствии записи, ожидается 404.
    @Test
    void deleteMessage_shouldThrowNotFound_whenAuthorizedMessageDoesNotExist() {
        // Arrange
        when(authorization.canDeleteMessage(MESSAGE_ID, ACTOR_EMAIL)).thenReturn(true);
        when(messageDao.find(MESSAGE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.deleteMessage(MESSAGE_ID, ACTOR_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(messageDao, never()).delete(MESSAGE_ID);
    }

    private static CreateMessageDto createRequest(String text) {
        return new CreateMessageDto(DIALOG_ID, null, text);
    }

    private static User user() {
        User user = new User();
        user.setUserId(UUID.fromString("00000000-0000-0000-0000-000000000103"));
        user.setEmail(ACTOR_EMAIL);
        return user;
    }

    private static Message message(LocalDateTime sentAt) {
        Message message = new Message();
        message.setMessageId(MESSAGE_ID);
        message.setSentAt(sentAt);
        message.setIsRead(false);
        return message;
    }

    private record UpdateOutcome(MessageDto dto, String encryptedText) { }
}
