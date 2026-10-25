package io.github.maxim.controller;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.service.UserModerationLogService;
import io.github.maxim.security.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user-moderation-logs")
public class UserModerationLogController {

    private final UserModerationLogService service;
    private final AuthorizationService authorization;

    @Autowired
    public UserModerationLogController(UserModerationLogService service, AuthorizationService authorization) {
        this.service = service;
        this.authorization = authorization;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UserModerationLogDto create(@Valid @RequestBody UserModerationLogDto dto, Authentication authentication) {
        dto.setPerformedBy(authorization.getCurrentUserId(authentication.getName()));
        return service.create(dto);
    }

    @GetMapping
    @Secured("ROLE_ADMIN")
    public List<UserModerationLogDto> readAll() {
        return service.getAllLogs();
    }

    @GetMapping("/{id}")
    @Secured("ROLE_ADMIN")
    public UserModerationLogDto read(@PathVariable Long id) {
        return service.getUserModerationLog(id);
    }

    @PutMapping("/{id}")
    @Secured("ROLE_ADMIN")
    public UserModerationLogDto update(@PathVariable Long id, @Valid @RequestBody UserModerationLogDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Secured("ROLE_ADMIN")
    public String delete(@PathVariable Long id) {
        service.deleteLog(id);
        return "Deleted id = " + id;
    }
}
