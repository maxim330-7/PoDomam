package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingImageDto;
import io.github.maxim.dto.UpdateListingImageDto;
import io.github.maxim.service.ListingImageService;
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
@RequestMapping("/api/images")
public class ListingImageController {

    private final ListingImageService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public ListingImageController(ListingImageService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    @PostMapping
    public String create(@RequestBody CreateListingImageDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    @GetMapping
    public String readAll() {
        return jsonHelper.toJson(service.getAllImages());
    }

    @GetMapping("/{id}")
    public String read(@PathVariable Long id) {
        return jsonHelper.toJson(service.getImage(id));
    }

    @GetMapping("listings/{listingId}")
    public String readByListing(@PathVariable Long listingId) {
        return jsonHelper.toJson(service.getImagesByListing(listingId));
    }

    @PutMapping("/{id}")
    public String update(@PathVariable Long id, @RequestBody UpdateListingImageDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteImage(id);
        return "Deleted id = " + id;
    }
}