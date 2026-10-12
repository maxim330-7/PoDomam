package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingStatusHistoryDto;
import io.github.maxim.dto.UpdateListingStatusHistoryDto;
import io.github.maxim.service.ListingStatusHistoryService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;


@Controller
public class ListingStatusHistoryController {

    private final ListingStatusHistoryService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public ListingStatusHistoryController(ListingStatusHistoryService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(CreateListingStatusHistoryDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        CreateListingStatusHistoryDto dto = jsonHelper.fromJson(json, CreateListingStatusHistoryDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllEntries());
    }

    public String read(Long id) {
        return jsonHelper.toJson(service.getEntry(id));
    }

    public String update(Long id, UpdateListingStatusHistoryDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateListingStatusHistoryDto dto = jsonHelper.fromJson(json, UpdateListingStatusHistoryDto.class);
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteEntry(id);
        return "Deleted id = " + id;
    }
}