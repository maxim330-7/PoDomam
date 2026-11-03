package io.github.maxim.controller;

import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.service.DialogService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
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
    @ResponseStatus(HttpStatus.CREATED)
    public DialogDto create(@Valid @RequestBody CreateDialogDto dto, Authentication authentication) {
        return service.create(dto, authentication.getName());
    }

    @GetMapping("/user/{id}")
    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name)")
    public List<DialogDto> getDialogsForUser(@PathVariable Long id, Authentication authentication){
        return service.getDialogsForUser(id, authentication.getName());
    }

    @GetMapping("/support")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public List<DialogDto> getSupportDialogs(Authentication authentication) {
        return service.getAllSupportDialogs(authentication.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.canReadDialog(#p0, authentication.name)")
    public DialogDto read(@PathVariable Long id, Authentication authentication) {
        return service.getDialog(id, authentication.getName());
    }

    @PatchMapping("/{id}")
    @PreAuthorize("@authorization.canClaimSupportDialog(#p0, authentication.name)")
    public DialogDto update(@PathVariable Long id, Authentication authentication) {
        return service.update(id, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@authorization.canReadDialog(#p0, authentication.name)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        service.deleteDialog(id, authentication.getName());
    }
}
