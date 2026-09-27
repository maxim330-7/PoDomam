package io.github.maxim.service;

import io.github.maxim.dto.BuildingsDto;
import io.github.maxim.dto.CreateBuildingsDto;
import io.github.maxim.dto.UpdateBuildingsDto;

import java.util.List;
import java.util.Optional;

public interface BuildingsService {
    BuildingsDto create(CreateBuildingsDto dto);
    Optional<BuildingsDto> getBuilding(Long id);
    List<BuildingsDto> getAllBuildings();
    BuildingsDto update(Long id, UpdateBuildingsDto dto);
    void deleteBuilding(Long id);
}