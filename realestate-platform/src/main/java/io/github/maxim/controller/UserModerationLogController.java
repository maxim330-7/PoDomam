package io.github.maxim.controller;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.service.UserModerationLogService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;


@Controller
public class UserModerationLogController {
    private final UserModerationLogService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public UserModerationLogController(UserModerationLogService service,
                                       JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(UserModerationLogDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        UserModerationLogDto dto = jsonHelper.fromJson(json, UserModerationLogDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllLogs());
    }

    public String read(Long id) {
        return jsonHelper.toJson(service.getUserModerationLog(id));
    }

    public String update(Long id, UserModerationLogDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UserModerationLogDto dto = jsonHelper.fromJson(json, UserModerationLogDto.class);
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteLog(id);
        return "Deleted id = " + id;
    }

}
