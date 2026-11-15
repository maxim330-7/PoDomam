package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import io.github.maxim.dto.PageResponse;

public interface MessageService {
    MessageDto create(CreateMessageDto dto, String actorEmail);
    MessageDto getMessage(UUID id, String actorEmail);
    PageResponse<MessageDto> getMessagesByDialog(UUID dialogId, String actorEmail, int page, int size);
    MessageDto update(UUID id, UpdateMessageDto dto, String actorEmail);
    void deleteMessage(UUID id, String actorEmail);
}
