package io.github.maxim.controller;

import java.util.UUID;

import io.github.maxim.dto.CreateMessageDto;
import io.github.maxim.dto.MessageDto;
import io.github.maxim.dto.UpdateMessageDto;
import io.github.maxim.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import io.github.maxim.dto.PageResponse;
import io.github.maxim.util.Pagination;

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
    @ResponseStatus(HttpStatus.CREATED)
    public MessageDto create(@Valid @RequestBody CreateMessageDto dto, Authentication authentication) {
        return service.create(dto, authentication.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.canReadMessage(#p0, authentication.name)")
    public MessageDto read(@PathVariable UUID id, Authentication authentication) {
        return service.getMessage(id, authentication.getName());
    }

    @GetMapping("/dialogs/{dialogId}")
    @PreAuthorize("@authorization.canReadMessagesInDialog(#p0, authentication.name)")
    public PageResponse<MessageDto> readByDialog(@PathVariable UUID dialogId,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size,
                                                  Authentication authentication) {
        return service.getMessagesByDialog(dialogId, authentication.getName(),
                Pagination.validatePage(page), Pagination.validateSize(size));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.canEditMessage(#p0, authentication.name)")
    public MessageDto update(@PathVariable UUID id, @Valid @RequestBody UpdateMessageDto dto,
                             Authentication authentication) {
        return service.update(id, dto, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@authorization.canDeleteMessage(#p0, authentication.name)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, Authentication authentication) {
        service.deleteMessage(id, authentication.getName());
    }
}
