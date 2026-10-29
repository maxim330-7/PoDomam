package io.github.maxim.controller;

import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;
import io.github.maxim.service.BuildingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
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
@RequestMapping("/api/buildings")
public class BuildingController {

    private final BuildingService service;

    @Autowired
    public BuildingController(BuildingService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated() and @authorization.isAccountWritable(authentication.name)")
    //`USER`, если аккаунт не заблокирован ('ADMIN', 'MODERATOR')
    public BuildingDto create(@Valid  @RequestBody CreateBuildingDto dto) {
        return service.create(dto);
    }

    @GetMapping
    //все
    public List<BuildingDto> readAll() {
        return service.getAllBuildings();
    }

    @GetMapping("/{id}")
    //все
    public BuildingDto read(@PathVariable Long id) {
        return service.getBuilding(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    //ADMIN и MODERATOR
    public BuildingDto update(@PathVariable Long id, @RequestBody UpdateBuildingDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Secured("ROLE_ADMIN")
    //ADMIN
    public String delete(@PathVariable Long id) {
        service.deleteBuilding(id);
        return "Deleted id = " + id;
    }
}
