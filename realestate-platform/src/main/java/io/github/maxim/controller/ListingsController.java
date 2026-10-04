package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingsDto;
import io.github.maxim.dto.UpdateListingsDto;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.service.ListingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.NoSuchElementException;

@Component
public class ListingsController {

    private final ListingsService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public ListingsController(ListingsService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(CreateListingsDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        CreateListingsDto dto = objectMapper.readValue(json, CreateListingsDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllListings());
    }

    public String read(Long id) {
        return objectMapper.writeValueAsString(service.getListing(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id)));
    }

    public String update(Long id, UpdateListingsDto dto) {
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateListingsDto dto = objectMapper.readValue(json, UpdateListingsDto.class);
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String changeStatus(Long id, ListingStatusType status, Long performedBy) {
        return objectMapper.writeValueAsString(service.changeStatus(id, status, performedBy));
    }

    public String delete(Long id) {
        service.deleteListing(id);
        return "Deleted id = " + id;
    }
}