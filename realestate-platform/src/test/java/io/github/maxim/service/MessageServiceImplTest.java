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
        dialog.setDialogId(io.github.maxim.TestIds.id(4));
        User sender = new User();
        sender.setUserId(io.github.maxim.TestIds.id(8));
        Message message = new Message();
        MessageDto expected = new MessageDto();
        CreateMessageDto request = new CreateMessageDto(io.github.maxim.TestIds.id(4), io.github.maxim.TestIds.id(999), "text");
        when(authorization.canSendMessage(io.github.maxim.TestIds.id(4), "buyer@example.com")).thenReturn(true);
        when(dialogRepository.findById(io.github.maxim.TestIds.id(4))).thenReturn(Optional.of(dialog));
        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(sender));
        when(mapper.toEntity(request)).thenReturn(message);
        when(repository.save(message)).thenReturn(message);
        when(mapper.toDto(message)).thenReturn(expected);

        assertEquals(expected, service.create(request, "buyer@example.com"));

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(repository).save(captor.capture());
        assertEquals(io.github.maxim.TestIds.id(4), captor.getValue().getDialog().getDialogId());
        assertEquals(io.github.maxim.TestIds.id(8), captor.getValue().getSender().getUserId());
        assertTrue(captor.getValue().getSentAt().isBefore(LocalDateTime.now().plusSeconds(1)));
        verify(dialogRepository).findById(io.github.maxim.TestIds.id(4));
        verify(userRepository).findByEmail("buyer@example.com");
    }

    @Test
    void create_deniesWhenUserCannotSend() {
        when(authorization.canSendMessage(io.github.maxim.TestIds.id(4), "blocked@example.com")).thenReturn(false);
        assertThrows(AccessDeniedException.class,
                () -> service.create(new CreateMessageDto(io.github.maxim.TestIds.id(4), io.github.maxim.TestIds.id(8), "text"), "blocked@example.com"));
        verify(dialogRepository, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test
    void getMessage_marksReadOnlyAfterCheckingAccess() {
        Message message = new Message();
        message.setMessageId(io.github.maxim.TestIds.id(2));
        when(authorization.canReadMessage(io.github.maxim.TestIds.id(2), "buyer@example.com")).thenReturn(true);
        when(repository.findById(io.github.maxim.TestIds.id(2))).thenReturn(Optional.of(message));
        when(repository.save(message)).thenReturn(message);
        when(mapper.toDto(message)).thenReturn(new MessageDto());

        service.getMessage(io.github.maxim.TestIds.id(2), "buyer@example.com");

        assertTrue(message.getIsRead());
        verify(repository).save(message);
    }

    @Test
    void getMessagesByDialog_usesDialogRepositoryOnlyForAuthorizedParticipant() {
        when(authorization.canReadMessagesInDialog(io.github.maxim.TestIds.id(6), "buyer@example.com")).thenReturn(true);
        when(repository.findByDialogId(io.github.maxim.TestIds.id(6), 0, 20)).thenReturn(List.of());

        assertEquals(List.of(), service.getMessagesByDialog(io.github.maxim.TestIds.id(6), "buyer@example.com", 0, 20).getContent());
        verify(repository).findByDialogId(io.github.maxim.TestIds.id(6), 0, 20);
    }

    @Test
    void update_changesTextButDoesNotAcceptReadFlagFromRequest() {
        Message message = new Message();
        message.setMessageId(io.github.maxim.TestIds.id(3));
        message.setIsRead(false);
        when(authorization.canEditMessage(io.github.maxim.TestIds.id(3), "author@example.com")).thenReturn(true);
        when(repository.findById(io.github.maxim.TestIds.id(3))).thenReturn(Optional.of(message));
        when(repository.save(message)).thenReturn(message);
        when(mapper.toDto(message)).thenReturn(new MessageDto());

        service.update(io.github.maxim.TestIds.id(3), new UpdateMessageDto("changed", true), "author@example.com");

        assertEquals("changed", message.getEncryptedText());
        assertFalse(message.getIsRead());
        verify(repository).save(message);
    }

    @Test
    void deleteMessage_usesMessageRepositoryForDeletion() {
        when(authorization.canDeleteMessage(io.github.maxim.TestIds.id(13), "author@example.com")).thenReturn(true);
        when(repository.findById(io.github.maxim.TestIds.id(13))).thenReturn(Optional.of(new Message()));

        service.deleteMessage(io.github.maxim.TestIds.id(13), "author@example.com");

        verify(repository).deleteById(io.github.maxim.TestIds.id(13));
    }
}
