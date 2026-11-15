package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;

import java.util.List;

public interface BuildingService {
    BuildingDto create(CreateBuildingDto dto);
    BuildingDto getBuilding(UUID id);
    List<BuildingDto> getAllBuildings();
    BuildingDto update(UUID id, UpdateBuildingDto dto);
    void deleteBuilding(UUID id);
}