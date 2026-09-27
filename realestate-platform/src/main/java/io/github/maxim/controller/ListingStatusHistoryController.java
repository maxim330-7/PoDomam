package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingStatusHistoryDto;
import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.UpdateListingStatusHistoryDto;
import io.github.maxim.service.ListingStatusHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.NoSuchElementException;

@Component
public class ListingStatusHistoryController {

    private final ListingStatusHistoryService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public ListingStatusHistoryController(ListingStatusHistoryService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(CreateListingStatusHistoryDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        CreateListingStatusHistoryDto dto = objectMapper.readValue(json, CreateListingStatusHistoryDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllEntries());
    }

    public String read(Long id) {
        return objectMapper.writeValueAsString(service.getEntry(id)
                .orElseThrow(() -> new NoSuchElementException("History entry not found: id=" + id)));
    }

    public String update(Long id, UpdateListingStatusHistoryDto dto) {
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateListingStatusHistoryDto dto = objectMapper.readValue(json, UpdateListingStatusHistoryDto.class);
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteEntry(id);
        return "Deleted id = " + id;
    }
}