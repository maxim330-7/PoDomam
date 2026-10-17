package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.service.ListingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService service;

    @Autowired
    public ListingController(ListingService service) {
        this.service = service;
    }

    @PostMapping
    public ListingDto create(@RequestBody CreateListingDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<ListingDto> readAll() {
        return service.getAllListings();
    }

    @GetMapping("/{id}")
    public ListingDto read(@PathVariable Long id) {
        return service.getListing(id);
    }

    @GetMapping("/{id}/with-building")
    public ListingDto readWithBuilding(@PathVariable Long id) {
        return service.getListingWithBuilding(id);
    }

    @GetMapping("/by-price")
    public List<ListingDto> readByPriceRange(@RequestParam BigDecimal min, @RequestParam BigDecimal max) {
        return service.getListingsByPriceRange(min, max);
    }

    @PutMapping("/{id}")
    public ListingDto update(@PathVariable Long id, @RequestBody UpdateListingDto dto) {
        return service.update(id, dto);
    }

    @PutMapping("/{id}/status")
    public ListingDto changeStatus(@PathVariable Long id, @RequestParam ListingStatusType status, @RequestParam Long performedBy) {
        return service.changeStatus(id, status, performedBy);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteListing(id);
        return "Deleted id = " + id;
    }
}