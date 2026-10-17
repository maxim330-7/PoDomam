package io.github.maxim.controller;

import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import io.github.maxim.service.MessageService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public MessageController(MessageService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    @PostMapping
    public String create(@RequestBody CreateMessageDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    @GetMapping
    public String readAll() {
        return jsonHelper.toJson(service.getAllMessages());
    }

    @GetMapping("/{id}")
    public String read(@PathVariable Long id) {
        return jsonHelper.toJson(service.getMessage(id));
    }

    @GetMapping("dialogs/{dialogId}")
    public String readByDialog(@PathVariable Long dialogId) {
        return jsonHelper.toJson(service.getMessagesByDialog(dialogId));
    }

    @PutMapping("/{id}")
    public String update(@PathVariable Long id, @RequestBody UpdateMessageDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    @PutMapping("/{id}/mark-as-read")
    public String markAsRead(@PathVariable Long id) {
        return jsonHelper.toJson(service.markAsRead(id));
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteMessage(id);
        return "Deleted id = " + id;
    }
}