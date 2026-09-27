package io.github.maxim.controller;

import io.github.maxim.dto.CreateUsersDto;
import io.github.maxim.dto.UpdateUsersDto;
import io.github.maxim.dto.UsersDto;
import io.github.maxim.service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.util.NoSuchElementException;

@Component
public class UsersController {
    private final UsersService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public UsersController(UsersService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(CreateUsersDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        CreateUsersDto dto = objectMapper.readValue(json, CreateUsersDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllUsers());
    }

    public String read(Long id) {
        return objectMapper.writeValueAsString(service.getUser(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: id=" + id)));
    }

    public String update(Long id, UpdateUsersDto dto) {
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateUsersDto dto = objectMapper.readValue(json, UpdateUsersDto.class);
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteUser(id);
        return "Deleted id = " + id;
    }
}