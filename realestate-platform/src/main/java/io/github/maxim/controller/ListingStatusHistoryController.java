package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingStatusHistoryDto;
import io.github.maxim.dto.UpdateListingStatusHistoryDto;
import io.github.maxim.service.ListingStatusHistoryService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/status-history")
public class ListingStatusHistoryController {

    private final ListingStatusHistoryService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public ListingStatusHistoryController(ListingStatusHistoryService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    @PostMapping
    public String create(@RequestBody CreateListingStatusHistoryDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    @GetMapping
    public String readAll() {
        return jsonHelper.toJson(service.getAllEntries());
    }

    @GetMapping("/{id}")
    public String read(@PathVariable Long id) {
        return jsonHelper.toJson(service.getEntry(id));
    }

    @PutMapping("/{id}")
    public String update(@PathVariable Long id, @RequestBody UpdateListingStatusHistoryDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteEntry(id);
        return "Deleted id = " + id;
    }
}