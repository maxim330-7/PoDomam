package io.github.maxim.controller;

import io.github.maxim.dto.CreateUserDto;
import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.service.UserService;
import io.github.maxim.util.JsonHelper;
import org.springframework.stereotype.Controller;

@Controller
public class UserController {

    private final UserService service;
    private final JsonHelper jsonHelper;

    public UserController(UserService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(CreateUserDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String jsonBody) {
        CreateUserDto dto = jsonHelper.fromJson(jsonBody, CreateUserDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllUsers());
    }

    public String read(Long id) {
        return jsonHelper.toJson(service.getUser(id));
    }

    public String update(Long id, UpdateUserDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String update(Long id, String jsonBody) {
        UpdateUserDto dto = jsonHelper.fromJson(jsonBody, UpdateUserDto.class);
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteUser(id);
        return "Deleted id = " + id;
    }
}