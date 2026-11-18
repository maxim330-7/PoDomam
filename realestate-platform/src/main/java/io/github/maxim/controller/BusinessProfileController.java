package io.github.maxim.controller;

import java.util.UUID;

import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.PublicBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.service.BusinessProfileService;
import io.github.maxim.security.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/business-profiles")
public class BusinessProfileController {

    private final BusinessProfileService service;
    private final AuthorizationService authorization;

    @Autowired
    public BusinessProfileController(BusinessProfileService service, AuthorizationService authorization) {
        this.service = service;
        this.authorization = authorization;
    }

    @PostMapping
    @PreAuthorize("@authorization.isCurrentUser(#p0.userId, authentication.name) and @authorization.isAccountWritable(authentication.name)")
    @ResponseStatus(HttpStatus.CREATED)
    public BusinessProfileDto create(@Valid  @RequestBody CreateBusinessProfileDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<PublicBusinessProfileDto> getAll() {
        return service.getAllProfiles();
    }

    @GetMapping("/{id}")
    public PublicBusinessProfileDto read(@PathVariable UUID id) {
        return service.getProfile(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name)")
    public BusinessProfileDto update(@PathVariable UUID id, @Valid @RequestBody UpdateBusinessProfileDto dto) {
        return service.update(id, dto);
    }

    @PatchMapping("/{id}/verify")
    @PreAuthorize("hasRole('ADMIN') and @authorization.isAccountWritable(authentication.name)")
    public BusinessProfileDto verify(@PathVariable UUID id, Authentication authentication) {
        return service.verify(id, authorization.getCurrentUserId(authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isCurrentUser(#p0, authentication.name)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.deleteProfile(id);
    }
}
