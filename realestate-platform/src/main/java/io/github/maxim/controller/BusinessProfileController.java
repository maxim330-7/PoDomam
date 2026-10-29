package io.github.maxim.controller;

import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.service.BusinessProfileService;
import io.github.maxim.security.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
    // владелец профиля с аккаунтом, который не удален и не заблокирован администратором
    public BusinessProfileDto create(@Valid  @RequestBody CreateBusinessProfileDto dto) {
        return service.create(dto);
    }

    @GetMapping
    //все
    public List<BusinessProfileDto> readAll() {
        return service.getAllProfiles();
    }

    @GetMapping("/{id}")
    //все
    public BusinessProfileDto read(@PathVariable Long id) {
        return service.getProfile(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name)")
    // владелец профиля с аккаунтом, который не удален и не заблокирован администратором
    public BusinessProfileDto update(@PathVariable Long id, @RequestBody UpdateBusinessProfileDto dto) {
        return service.update(id, dto);
    }

    @PutMapping("/{id}/verify")
    @Secured("ROLE_ADMIN")
    //ADMIN
    public BusinessProfileDto verify(@PathVariable Long id, Authentication authentication) {
        return service.verify(id, authorization.getCurrentUserId(authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isCurrentUser(#p0, authentication.name)")
    //ADMIN или владелец профиля
    public String delete(@PathVariable Long id) {
        service.deleteProfile(id);
        return "Deleted id = " + id;
    }
}
