package io.github.maxim.controller;

import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.service.DialogService;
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
@RequestMapping("/api/dialogs")
public class DialogController {

    private final DialogService service;

    @Autowired
    public DialogController(DialogService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    // Доступ: любой авторизованный пользователь; покупатель определяется по Authentication.
    public DialogDto create(@Valid @RequestBody CreateDialogDto dto, Authentication authentication) {
        return service.create(dto, authentication.getName());
    }

    @GetMapping("/user/{id}")
    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name)")
    // Доступ: только владелец запрашиваемого списка диалогов.
    public List<DialogDto> getDialogsForUser(@PathVariable Long id, Authentication authentication){
        return service.getDialogsForUser(id, authentication.getName());
    }

    @GetMapping("/support")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    // Доступ: ADMIN и MODERATOR.
    public List<DialogDto> getSupportDialogs(Authentication authentication) {
        return service.getAllSupportDialogs(authentication.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.canReadDialog(#p0, authentication.name)")
    // Доступ: участник диалога или назначенный сотрудник поддержки.
    public DialogDto read(@PathVariable Long id, Authentication authentication) {
        return service.getDialog(id, authentication.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.canClaimSupportDialog(#p0, authentication.name)")
    // Доступ: ADMIN или MODERATOR, если диалог поддержки ещё свободен.
    public DialogDto update(@PathVariable Long id, Authentication authentication) {
        return service.update(id, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@authorization.canReadDialog(#p0, authentication.name)")
    // Доступ: участник диалога или назначенный сотрудник поддержки.
    public String delete(@PathVariable Long id, Authentication authentication) {
        service.deleteDialog(id, authentication.getName());
        return "Deleted id = " + id;
    }
}
