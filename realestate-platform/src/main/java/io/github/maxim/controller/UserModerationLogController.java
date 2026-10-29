package io.github.maxim.controller;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.service.UserModerationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user-moderation-logs")
public class UserModerationLogController {

    private final UserModerationLogService service;

    @Autowired
    public UserModerationLogController(UserModerationLogService service) {
        this.service = service;
    }

    @GetMapping
    @Secured("ROLE_ADMIN")
    // Доступ: только ADMIN.
    public List<UserModerationLogDto> readAll() {
        return service.getAllLogs();
    }

    @GetMapping("/{id}")
    @Secured("ROLE_ADMIN")
    // Доступ: только ADMIN.
    public UserModerationLogDto read(@PathVariable Long id) {
        return service.getUserModerationLog(id);
    }
}
