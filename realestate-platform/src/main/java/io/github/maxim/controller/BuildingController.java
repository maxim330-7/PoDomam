package io.github.maxim.controller;

import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;
import io.github.maxim.service.BuildingService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;


@Controller
public class BuildingController {
    private final BuildingService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public BuildingController(BuildingService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(CreateBuildingDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        CreateBuildingDto dto = jsonHelper.fromJson(json, CreateBuildingDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllBuildings());
    }

    public String read(Long id) {
        return jsonHelper.toJson(service.getBuilding(id));
    }

    public String update(Long id, UpdateBuildingDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateBuildingDto dto = jsonHelper.fromJson(json, UpdateBuildingDto.class);
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteBuilding(id);
        return "Deleted id = " + id;
    }
}