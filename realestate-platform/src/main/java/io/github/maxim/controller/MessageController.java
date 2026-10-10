package io.github.maxim.controller;

import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import io.github.maxim.service.MessageService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;


@Controller
public class MessageController {

    private final MessageService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public MessageController(MessageService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(CreateMessageDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        CreateMessageDto dto = jsonHelper.fromJson(json, CreateMessageDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllMessages());
    }

    public String read(Long id) {
        return jsonHelper.toJson(service.getMessage(id));
    }

    public String readByDialog(Long dialogId) {
        return jsonHelper.toJson(service.getMessagesByDialog(dialogId));
    }

    public String update(Long id, UpdateMessageDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateMessageDto dto = jsonHelper.fromJson(json, UpdateMessageDto.class);
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String markAsRead(Long id) {
        return jsonHelper.toJson(service.markAsRead(id));
    }

    public String delete(Long id) {
        service.deleteMessage(id);
        return "Deleted id = " + id;
    }
}