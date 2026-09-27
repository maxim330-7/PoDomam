package io.github.maxim.controller;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.service.UserModerationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.util.NoSuchElementException;


@Component
public class UserModerationLogController {
    private final UserModerationLogService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public UserModerationLogController(UserModerationLogService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(UserModerationLogDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        UserModerationLogDto dto = objectMapper.readValue(json, UserModerationLogDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllLogs());
    }

    public String read(Long id) {
        return objectMapper.writeValueAsString(service.getUserModerationLog(id)
                .orElseThrow(() -> new NoSuchElementException("Log not found: id=" + id)));
    }

    public String update(Long id, UserModerationLogDto dto) {
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UserModerationLogDto dto = objectMapper.readValue(json, UserModerationLogDto.class);
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteLog(id);
        return "Deleted id = " + id;
    }
}
