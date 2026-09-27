package io.github.maxim.controller;

import io.github.maxim.dto.BuildingsDto;
import io.github.maxim.dto.CreateBuildingsDto;
import io.github.maxim.dto.UpdateBuildingsDto;
import io.github.maxim.service.BuildingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.NoSuchElementException;

@Component
public class BuildingsController {

    private final BuildingsService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public BuildingsController(BuildingsService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(CreateBuildingsDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        CreateBuildingsDto dto = objectMapper.readValue(json, CreateBuildingsDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllBuildings());
    }

    public String read(Long id) {
        return objectMapper.writeValueAsString(service.getBuilding(id)
                .orElseThrow(() -> new NoSuchElementException("Building not found: id=" + id)));
    }

    public String update(Long id, UpdateBuildingsDto dto) {
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateBuildingsDto dto = objectMapper.readValue(json, UpdateBuildingsDto.class);
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteBuilding(id);
        return "Deleted id = " + id;
    }
}