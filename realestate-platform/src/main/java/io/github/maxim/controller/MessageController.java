package io.github.maxim.controller;

import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import io.github.maxim.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService service;

    @Autowired
    public MessageController(MessageService service) {
        this.service = service;
    }

    @PostMapping
    public MessageDto create(@RequestBody CreateMessageDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<MessageDto> readAll() {
        return service.getAllMessages();
    }

    @GetMapping("/{id}")
    public MessageDto read(@PathVariable Long id) {
        return service.getMessage(id);
    }

    @GetMapping("/dialogs/{dialogId}")
    public List<MessageDto> readByDialog(@PathVariable Long dialogId) {
        return service.getMessagesByDialog(dialogId);
    }

    @PutMapping("/{id}")
    public MessageDto update(@PathVariable Long id, @RequestBody UpdateMessageDto dto) {
        return service.update(id, dto);
    }

    @PutMapping("/{id}/mark-as-read")
    public MessageDto markAsRead(@PathVariable Long id) {
        return service.markAsRead(id);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteMessage(id);
        return "Deleted id = " + id;
    }
}