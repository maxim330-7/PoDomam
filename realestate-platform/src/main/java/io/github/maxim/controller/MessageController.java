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
import org.springframework.security.core.Authentication;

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
    @PreAuthorize("@authorization.canSendMessage(#p0.dialogId, authentication.name)")
    // Доступ: участник диалога, которому разрешена переписка; отправитель берётся из Authentication.
    public MessageDto create(@Valid @RequestBody CreateMessageDto dto, Authentication authentication) {
        return service.create(dto, authentication.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.canReadMessage(#p0, authentication.name)")
    // Доступ: участник диалога, содержащего сообщение.
    public MessageDto read(@PathVariable Long id, Authentication authentication) {
        return service.getMessage(id, authentication.getName());
    }

    @GetMapping("/dialogs/{dialogId}")
    @PreAuthorize("@authorization.canReadMessagesInDialog(#p0, authentication.name)")
    // Доступ: участник указанного диалога.
    public List<MessageDto> readByDialog(@PathVariable Long dialogId, Authentication authentication) {
        return service.getMessagesByDialog(dialogId, authentication.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.canEditMessage(#p0, authentication.name)")
    // Доступ: автор сообщения, которому разрешена переписка и редактирование.
    public MessageDto update(@PathVariable Long id, @Valid @RequestBody UpdateMessageDto dto,
                             Authentication authentication) {
        return service.update(id, dto, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@authorization.canDeleteMessage(#p0, authentication.name)")
    // Доступ: автор сообщения, которому разрешена переписка и удаление.
    public String delete(@PathVariable Long id, Authentication authentication) {
        service.deleteMessage(id, authentication.getName());
        return "Deleted id = " + id;
    }
}
