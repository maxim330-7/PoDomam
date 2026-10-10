package io.github.maxim.service;

import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;

import java.util.List;
import java.util.Optional;

public interface BuildingService {
    BuildingDto create(CreateBuildingDto dto);
    BuildingDto getBuilding(Long id);
    List<BuildingDto> getAllBuildings();
    BuildingDto update(Long id, UpdateBuildingDto dto);
    void deleteBuilding(Long id);
}