package io.github.maxim.controller;

import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;
import io.github.maxim.service.BuildingService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/buildings")
public class BuildingController {
    private final BuildingService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public BuildingController(BuildingService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    @PostMapping
    public String create(@RequestBody CreateBuildingDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    @GetMapping
    public String readAll() {
        return jsonHelper.toJson(service.getAllBuildings());
    }

    @GetMapping("/{id}")
    public String read(@PathVariable Long id) {
        return jsonHelper.toJson(service.getBuilding(id));
    }

    @PutMapping("/{id}")
    public String update(@PathVariable Long id, @RequestBody UpdateBuildingDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteBuilding(id);
        return "Deleted id = " + id;
    }
}