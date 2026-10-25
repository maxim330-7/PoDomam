package io.github.maxim.controller;

import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import io.github.maxim.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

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
    @PreAuthorize("@authorization.canCreateMessage(#p0.dialogId, #p0.senderId, authentication)")
    public MessageDto create(@Valid @RequestBody CreateMessageDto dto) {
        return service.create(dto);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<MessageDto> readAll(org.springframework.security.core.Authentication authentication) {
        return service.getMessagesForUser(authentication.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.canReadMessage(#p0, authentication)")
    public MessageDto read(@PathVariable Long id) {
        return service.getMessage(id);
    }

    @GetMapping("/dialogs/{dialogId}")
    @PreAuthorize("@authorization.canAccessDialog(#p0, authentication)")
    public List<MessageDto> readByDialog(@PathVariable Long dialogId) {
        return service.getMessagesByDialog(dialogId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.canModifyMessage(#p0, authentication)")
    public MessageDto update(@PathVariable Long id, @Valid @RequestBody UpdateMessageDto dto) {
        return service.update(id, dto);
    }

    @PutMapping("/{id}/mark-as-read")
    @PreAuthorize("@authorization.canMarkMessageRead(#p0, authentication)")
    public MessageDto markAsRead(@PathVariable Long id) {
        return service.markAsRead(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.canModifyMessage(#p0, authentication)")
    public String delete(@PathVariable Long id) {
        service.deleteMessage(id);
        return "Deleted id = " + id;
    }
}
