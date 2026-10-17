package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.service.ListingService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public ListingController(ListingService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    @PostMapping
    public String create(@RequestBody CreateListingDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    @GetMapping
    public String readAll() {
        return jsonHelper.toJson(service.getAllListings());
    }

    @GetMapping("/{id}")
    public String read(@PathVariable Long id) {
        return jsonHelper.toJson(service.getListing(id));
    }

    @GetMapping("/buildings/{id}")
    public String readWithBuilding(Long id) {
        return jsonHelper.toJson(service.getListingWithBuilding(id));
    }

    @GetMapping
    public String readByPriceRange(BigDecimal min, BigDecimal max) {
        return jsonHelper.toJson(service.getListingsByPriceRange(min, max));
    }

    @PutMapping("/{id}")
    public String update(@PathVariable Long id, @RequestBody UpdateListingDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    @PutMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam ListingStatusType status, @RequestParam Long performedBy) {
        return jsonHelper.toJson(service.changeStatus(id, status, performedBy));
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteListing(id);
        return "Deleted id = " + id;
    }
}