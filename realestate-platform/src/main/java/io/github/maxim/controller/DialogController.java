package io.github.maxim.controller;

import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.UpdateDialogDto;
import io.github.maxim.service.DialogService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;


@Controller
public class DialogController {

    private final DialogService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public DialogController(DialogService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(CreateDialogDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        CreateDialogDto dto = jsonHelper.fromJson(json, CreateDialogDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllDialogs());
    }

    public String read(Long id) {
        return jsonHelper.toJson(service.getDialog(id));
    }

    public String update(Long id, UpdateDialogDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateDialogDto dto = jsonHelper.fromJson(json, UpdateDialogDto.class);
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteDialog(id);
        return "Deleted id = " + id;
    }
}