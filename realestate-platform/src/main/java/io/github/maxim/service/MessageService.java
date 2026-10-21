package io.github.maxim.service;

import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import java.util.List;

public interface MessageService {
    MessageDto create(CreateMessageDto dto);
    MessageDto getMessage(Long id);
    List<MessageDto> getAllMessages();
    List<MessageDto> getMessagesForUser(String email);
    List<MessageDto> getMessagesByDialog(Long dialogId);
    MessageDto update(Long id, UpdateMessageDto dto);
    MessageDto markAsRead(Long id);
    void deleteMessage(Long id);
}
