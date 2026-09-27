package io.github.maxim.service;

import io.github.maxim.dto.CreateMessagesDto;
import io.github.maxim.dto.MessagesDto;
import io.github.maxim.dto.UpdateMessagesDto;

import java.util.List;
import java.util.Optional;

public interface MessagesService {
    MessagesDto create(CreateMessagesDto dto);
    Optional<MessagesDto> getMessage(Long id);
    List<MessagesDto> getAllMessages();
    List<MessagesDto> getMessagesByDialog(Long dialogId);
    MessagesDto update(Long id, UpdateMessagesDto dto);
    MessagesDto markAsRead(Long id);
    void deleteMessage(Long id);
}