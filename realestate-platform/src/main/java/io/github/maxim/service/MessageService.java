package io.github.maxim.service;

import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import java.util.List;

public interface MessageService {
    MessageDto create(CreateMessageDto dto, String actorEmail);
    MessageDto getMessage(Long id, String actorEmail);
    List<MessageDto> getMessagesByDialog(Long dialogId, String actorEmail);
    MessageDto update(Long id, UpdateMessageDto dto, String actorEmail);
    void deleteMessage(Long id, String actorEmail);
}
