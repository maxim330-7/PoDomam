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
    public DialogDto create(@Valid  @RequestBody CreateDialogDto dto) {
        return service.create(dto);
    }

    @GetMapping("/user/{id}")
    public List<DialogDto> getDialogsForUser(Long id){
        return service.getDialogsForUser(id);
    }

    @GetMapping("/support")
    public List<DialogDto> getSupportDialogs() {
        return service.getAllSupportDialogs();
    }

    @GetMapping("/{id}")
    public DialogDto read(@PathVariable Long id) {
        return service.getDialog(id);
    }

    @PutMapping("/{id}")
    public DialogDto update(@PathVariable Long id, @RequestBody UpdateDialogDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteDialog(id);
        return "Deleted id = " + id;
    }
}