package io.github.maxim.controller;

import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.service.BusinessProfileService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class BusinessProfileController {

    private final BusinessProfileService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public BusinessProfileController(BusinessProfileService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(CreateBusinessProfileDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        CreateBusinessProfileDto dto = jsonHelper.fromJson(json, CreateBusinessProfileDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllProfiles());
    }

    public String read(Long id) {
        return jsonHelper.toJson(service.getProfile(id));
    }

    public String update(Long id, UpdateBusinessProfileDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateBusinessProfileDto dto = jsonHelper.fromJson(json, UpdateBusinessProfileDto.class);
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteProfile(id);
        return "Deleted id = " + id;
    }

    public String verify(Long id, Long adminId) {
        return jsonHelper.toJson(service.verify(id, adminId));
    }
}