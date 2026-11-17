package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.BuildingFilterDto;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.dto.UpdateBuildingDto;

public interface BuildingService {
    BuildingDto create(CreateBuildingDto dto);
    BuildingDto getBuilding(UUID id);
    PageResponse<BuildingDto> getAllBuildings(BuildingFilterDto filter, int page, int size);
    BuildingDto update(UUID id, UpdateBuildingDto dto);
    void deleteBuilding(UUID id);
}
