package io.github.maxim.controller;

import io.github.maxim.dto.CreateBusinessProfilesDto;
import io.github.maxim.dto.UpdateBusinessProfilesDto;
import io.github.maxim.service.BusinessProfilesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.NoSuchElementException;

@Component
public class BusinessProfilesController {

    private final BusinessProfilesService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public BusinessProfilesController(BusinessProfilesService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(CreateBusinessProfilesDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        CreateBusinessProfilesDto dto = objectMapper.readValue(json, CreateBusinessProfilesDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllProfiles());
    }

    public String read(Long id) {
        return objectMapper.writeValueAsString(service.getProfile(id)
                .orElseThrow(() -> new NoSuchElementException("Business Profile not found: id=" + id)));
    }

    public String update(Long id, UpdateBusinessProfilesDto dto) {
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateBusinessProfilesDto dto = objectMapper.readValue(json, UpdateBusinessProfilesDto.class);
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteProfile(id);
        return "Deleted id = " + id;
    }

    public String verify(Long id, Long adminId) {
        return objectMapper.writeValueAsString(service.verify(id, adminId));
    }
}