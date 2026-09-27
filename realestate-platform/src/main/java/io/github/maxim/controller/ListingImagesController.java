package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingImagesDto;
import io.github.maxim.dto.ListingImagesDto;
import io.github.maxim.dto.UpdateListingImagesDto;
import io.github.maxim.service.ListingImagesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.NoSuchElementException;

@Component
public class ListingImagesController {

    private final ListingImagesService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public ListingImagesController(ListingImagesService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(CreateListingImagesDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        CreateListingImagesDto dto = objectMapper.readValue(json, CreateListingImagesDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllImages());
    }

    public String read(Long id) {
        return objectMapper.writeValueAsString(service.getImage(id)
                .orElseThrow(() -> new NoSuchElementException("Image not found: id=" + id)));
    }

    public String readByListing(Long listingId) {
        return objectMapper.writeValueAsString(service.getImagesByListing(listingId));
    }

    public String update(Long id, UpdateListingImagesDto dto) {
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateListingImagesDto dto = objectMapper.readValue(json, UpdateListingImagesDto.class);
        return objectMapper.writeValueAsString(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteImage(id);
        return "Deleted id = " + id;
    }
}