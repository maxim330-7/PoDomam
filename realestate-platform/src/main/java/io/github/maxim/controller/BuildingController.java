package io.github.maxim.controller;

import java.util.UUID;

import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.BuildingFilterDto;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.dto.UpdateBuildingDto;
import io.github.maxim.service.BuildingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import io.github.maxim.util.Pagination;

@RestController
@RequestMapping("/api/buildings")
public class BuildingController {

    private final BuildingService service;

    @Autowired
    public BuildingController(BuildingService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated() and @authorization.isAccountWritable(authentication.name)")
    @ResponseStatus(HttpStatus.CREATED)
    public BuildingDto create(@Valid  @RequestBody CreateBuildingDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public PageResponse<BuildingDto> getAll(@ModelAttribute BuildingFilterDto filter,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        return service.getAllBuildings(filter, Pagination.validatePage(page), Pagination.validateSize(size));
    }

    @GetMapping("/{id}")
    public BuildingDto read(@PathVariable UUID id) {
        return service.getBuilding(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR') and @authorization.isAccountWritable(authentication.name)")
    public BuildingDto update(@PathVariable UUID id, @Valid @RequestBody UpdateBuildingDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.deleteBuilding(id);
    }
}
