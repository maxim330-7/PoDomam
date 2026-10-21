package io.github.maxim.controller;

import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.service.BusinessProfileService;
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
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/business-profiles")
public class BusinessProfileController {

    private final BusinessProfileService service;

    @Autowired
    public BusinessProfileController(BusinessProfileService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("@authorization.isCurrentUser(#p0.userId, authentication.name)")
    public BusinessProfileDto create(@RequestBody CreateBusinessProfileDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<BusinessProfileDto> readAll() {
        return service.getAllProfiles();
    }

    @GetMapping("/{id}")
    public BusinessProfileDto read(@PathVariable Long id) {
        return service.getProfile(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isCurrentUser(#p0, authentication.name)")
    public BusinessProfileDto update(@PathVariable Long id, @RequestBody UpdateBusinessProfileDto dto) {
        return service.update(id, dto);
    }

    @PutMapping("/{id}/verify")
    @PreAuthorize("hasRole('ADMIN') and @authorization.isCurrentUser(#p1, authentication.name)")
    public BusinessProfileDto verify(@PathVariable Long id, @RequestParam Long adminId) {
        return service.verify(id, adminId);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isCurrentUser(#p0, authentication.name)")
    public String delete(@PathVariable Long id) {
        service.deleteProfile(id);
        return "Deleted id = " + id;
    }
}
