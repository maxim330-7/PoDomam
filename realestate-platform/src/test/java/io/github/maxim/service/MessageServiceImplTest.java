package io.github.maxim.service;

import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import io.github.maxim.dto.mapper.MessageMapper;
import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Message;
import io.github.maxim.entity.User;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.MessageRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.security.AuthorizationService;
import io.github.maxim.service.serviceimpl.MessageServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {
    @Mock MessageRepository repository;
    @Mock MessageMapper mapper;
    @Mock DialogRepository dialogRepository;
    @Mock UserRepository userRepository;
    @Mock Logger logger;
    @Mock AuthorizationService authorization;
    @InjectMocks MessageServiceImpl service;

    @Test
    void create_usesAuthenticatedSenderAndCorrectRepositories() {
        Dialog dialog = new Dialog();
        dialog.setDialogId(4L);
        User sender = new User();
        sender.setUserId(8L);
        Message message = new Message();
        MessageDto expected = new MessageDto();
        CreateMessageDto request = new CreateMessageDto(4L, 999L, "text");
        when(authorization.canSendMessage(4L, "buyer@example.com")).thenReturn(true);
        when(dialogRepository.findById(4L)).thenReturn(Optional.of(dialog));
        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(sender));
        when(mapper.toEntity(request)).thenReturn(message);
        when(repository.save(message)).thenReturn(message);
        when(mapper.toDto(message)).thenReturn(expected);

        assertEquals(expected, service.create(request, "buyer@example.com"));

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(repository).save(captor.capture());
        assertEquals(4L, captor.getValue().getDialog().getDialogId());
        assertEquals(8L, captor.getValue().getSender().getUserId());
        assertTrue(captor.getValue().getSentAt().isBefore(LocalDateTime.now().plusSeconds(1)));
        verify(dialogRepository).findById(4L);
        verify(userRepository).findByEmail("buyer@example.com");
    }

    @Test
    void create_deniesWhenUserCannotSend() {
        when(authorization.canSendMessage(4L, "blocked@example.com")).thenReturn(false);
        assertThrows(AccessDeniedException.class,
                () -> service.create(new CreateMessageDto(4L, 8L, "text"), "blocked@example.com"));
        verify(dialogRepository, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test
    void getMessage_marksReadOnlyAfterCheckingAccess() {
        Message message = new Message();
        message.setMessageId(2L);
        when(authorization.canReadMessage(2L, "buyer@example.com")).thenReturn(true);
        when(repository.findById(2L)).thenReturn(Optional.of(message));
        when(repository.save(message)).thenReturn(message);
        when(mapper.toDto(message)).thenReturn(new MessageDto());

        service.getMessage(2L, "buyer@example.com");

        assertTrue(message.getIsRead());
        verify(repository).save(message);
    }

    @Test
    void getMessagesByDialog_usesDialogRepositoryOnlyForAuthorizedParticipant() {
        when(authorization.canReadMessagesInDialog(6L, "buyer@example.com")).thenReturn(true);
        when(repository.findByDialogId(6L)).thenReturn(List.of());

        assertEquals(List.of(), service.getMessagesByDialog(6L, "buyer@example.com"));
        verify(repository).findByDialogId(6L);
    }

    @Test
    void update_changesTextButDoesNotAcceptReadFlagFromRequest() {
        Message message = new Message();
        message.setMessageId(3L);
        message.setIsRead(false);
        when(authorization.canEditMessage(3L, "author@example.com")).thenReturn(true);
        when(repository.findById(3L)).thenReturn(Optional.of(message));
        when(repository.save(message)).thenReturn(message);
        when(mapper.toDto(message)).thenReturn(new MessageDto());

        service.update(3L, new UpdateMessageDto("changed", true), "author@example.com");

        assertEquals("changed", message.getEncryptedText());
        assertFalse(message.getIsRead());
        verify(repository).save(message);
    }

    @Test
    void deleteMessage_usesMessageRepositoryForDeletion() {
        when(authorization.canDeleteMessage(13L, "author@example.com")).thenReturn(true);
        when(repository.findById(13L)).thenReturn(Optional.of(new Message()));

        service.deleteMessage(13L, "author@example.com");

        verify(repository).deleteById(13L);
    }
}
