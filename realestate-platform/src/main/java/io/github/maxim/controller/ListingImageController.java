package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingImageDto;
import io.github.maxim.dto.UpdateListingImageDto;
import io.github.maxim.service.ListingImageService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class ListingImageController {

    private final ListingImageService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public ListingImageController(ListingImageService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(CreateListingImageDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        CreateListingImageDto dto = jsonHelper.fromJson(json, CreateListingImageDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllImages());
    }

    public String read(Long id) {
        return jsonHelper.toJson(service.getImage(id));
    }

    public String readByListing(Long listingId) {
        return jsonHelper.toJson(service.getImagesByListing(listingId));
    }

    public String update(Long id, UpdateListingImageDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateListingImageDto dto = jsonHelper.fromJson(json, UpdateListingImageDto.class);
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String delete(Long id) {
        service.deleteImage(id);
        return "Deleted id = " + id;
    }
}