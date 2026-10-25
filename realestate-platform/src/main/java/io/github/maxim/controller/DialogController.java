package io.github.maxim.controller;

import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.UpdateDialogDto;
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
    @PreAuthorize("@authorization.canCreateDialog(#p0.buyerId, #p0.listingId, authentication.name)")
    public DialogDto create(@Valid  @RequestBody CreateDialogDto dto) {
        return service.create(dto);
    }

    @GetMapping("/user/{id}")
    @PreAuthorize("@authorization.ownsUser(#id, authentication.name)")
    public List<DialogDto> getDialogsForUser(Long id){
        return service.getDialogsForUser(id);
    }

    @GetMapping("/support")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public List<DialogDto> getSupportDialogs() {
        return service.getAllSupportDialogs();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.canAccessDialog(#p0, authentication)")
    public DialogDto read(@PathVariable Long id) {
        return service.getDialog(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.canAssignSupportAgent(#p0, #p1.assignedAdminId, authentication)")
    public DialogDto update(@PathVariable Long id, @RequestBody UpdateDialogDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.ownsDialog(#p0, authentication.name)")
    public String delete(@PathVariable Long id) {
        service.deleteDialog(id);
        return "Deleted id = " + id;
    }
}
