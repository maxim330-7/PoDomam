package io.github.maxim.controller;

import io.github.maxim.dto.CreateMessagesDto;
import io.github.maxim.dto.UpdateMessagesDto;
import io.github.maxim.service.MessagesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.NoSuchElementException;

@Component
public class MessagesController {

    private final MessagesService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public MessagesController(MessagesService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(CreateMessagesDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        CreateMessagesDto dto = objectMapper.readValue(json, CreateMessagesDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllMessages());
    }

    public String read(Long id) {
        return objectMapper.writeValueAsString(service.getMessage(id)
                .orElseThrow(() -> new NoSuchElementException("Message not found: id=" + id)));
    }

    public String readByDialog(Long dialogId) {
        return objectMapper.writeValueAsString(service.getMessagesByDialog(dialogId));
    }

    public String update(Long id, UpdateMessagesDto dto) {
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateMessagesDto dto = objectMapper.readValue(json, UpdateMessagesDto.class);
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String markAsRead(Long id) {
        return objectMapper.writeValueAsString(service.markAsRead(id));
    }

    public String delete(Long id) {
        service.deleteMessage(id);
        return "Deleted id = " + id;
    }
}