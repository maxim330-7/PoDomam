package io.github.maxim.controller;

import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.service.BusinessProfileService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/business-profiles")
public class BusinessProfileController {

    private final BusinessProfileService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public BusinessProfileController(BusinessProfileService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    @PostMapping
    public String create(@RequestBody CreateBusinessProfileDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    @GetMapping
    public String readAll() {
        return jsonHelper.toJson(service.getAllProfiles());
    }

    @GetMapping("/{id}")
    public String read(@PathVariable Long id) {
        return jsonHelper.toJson(service.getProfile(id));
    }

    @PutMapping("/{id}")
    public String update(@PathVariable Long id, @RequestBody UpdateBusinessProfileDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    @PutMapping("/{id}/verify")
    public String verify(@PathVariable Long id, @RequestParam Long adminId) {
        return jsonHelper.toJson(service.verify(id, adminId));
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteProfile(id);
        return "Deleted id = " + id;
    }
}