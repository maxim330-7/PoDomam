package io.github.maxim.controller;

import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.service.ListingService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;

@Controller
public class ListingController {

    private final ListingService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public ListingController(ListingService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(CreateListingDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        CreateListingDto dto = jsonHelper.fromJson(json, CreateListingDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllListings());
    }

    public String read(Long id) {
        return jsonHelper.toJson(service.getListing(id));
    }

    public String update(Long id, UpdateListingDto dto) {
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String update(Long id, String json) {
        UpdateListingDto dto = jsonHelper.fromJson(json, UpdateListingDto.class);
        return jsonHelper.toJson(service.update(id, dto));
    }

    public String changeStatus(Long id, ListingStatusType status, Long performedBy) {
        return jsonHelper.toJson(service.changeStatus(id, status, performedBy));
    }

    public String delete(Long id) {
        service.deleteListing(id);
        return "Deleted id = " + id;
    }

    public String readWithBuilding(Long id) {
        return jsonHelper.toJson(service.getListingWithBuilding(id));
    }

    public String readByPriceRange(BigDecimal min, BigDecimal max) {
        return jsonHelper.toJson(service.getListingsByPriceRange(min, max));
    }
}