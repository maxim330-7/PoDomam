package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingImageDto;
import io.github.maxim.dto.ListingImageDto;
import io.github.maxim.dto.UpdateListingImageDto;
import io.github.maxim.service.ListingImageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/images")
public class ListingImageController {

    private final ListingImageService service;

    @Autowired
    public ListingImageController(ListingImageService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("@authorization.ownsListing(#p0.listingId, authentication.name)")
    public ListingImageDto create(@Valid @RequestBody CreateListingImageDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<ListingImageDto> readAll() {
        return service.getAllImages();
    }

    @GetMapping("/{id}")
    public ListingImageDto read(@PathVariable Long id) {
        return service.getImage(id);
    }

    @GetMapping("/listings/{listingId}")
    public List<ListingImageDto> readByListing(@PathVariable Long listingId) {
        return service.getImagesByListing(listingId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.ownsImage(#p0, authentication.name)")
    public ListingImageDto update(@PathVariable Long id, @RequestBody UpdateListingImageDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.ownsImage(#p0, authentication.name)")
    public String delete(@PathVariable Long id) {
        service.deleteImage(id);
        return "Deleted id = " + id;
    }
}
