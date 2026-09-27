package io.github.maxim.controller;

import io.github.maxim.dto.CreateDialogsDto;
import io.github.maxim.dto.DialogsDto;
import io.github.maxim.dto.UpdateDialogsDto;
import io.github.maxim.service.DialogsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.NoSuchElementException;

@Component
public class DialogsController {

    private final DialogsService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public DialogsController(DialogsService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(CreateDialogsDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        CreateDialogsDto dto = objectMapper.readValue(json, CreateDialogsDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllDialogs());
    }

    public String read(Long id) {
        return objectMapper.writeValueAsString(service.getDialog(id)
                .orElseThrow(() -> new NoSuchElementException("Dialog not found: id=" + id)));
    }

    public String update(Long id, UpdateDialogsDto dto) {
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateDialogsDto dto = objectMapper.readValue(json, UpdateDialogsDto.class);
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteDialog(id);
        return "Deleted id = " + id;
    }
}