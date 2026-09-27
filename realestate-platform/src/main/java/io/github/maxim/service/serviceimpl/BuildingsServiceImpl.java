package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.BuildingsDatabase;
import io.github.maxim.dto.BuildingsDto;
import io.github.maxim.dto.CreateBuildingsDto;
import io.github.maxim.dto.UpdateBuildingsDto;
import io.github.maxim.dto.mapping.BuildingsMapping;
import io.github.maxim.entity.Buildings;
import io.github.maxim.service.BuildingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Component
public class BuildingsServiceImpl implements BuildingsService {

    private final BuildingsDatabase dao;
    private final BuildingsMapping mapping;

    @Autowired
    public BuildingsServiceImpl(BuildingsDatabase dao, BuildingsMapping mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public BuildingsDto create(CreateBuildingsDto dto) {
        Buildings entity = mapping.toEntity(dto);
        Buildings saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public Optional<BuildingsDto> getBuilding(Long id) {
        return dao.findById(id).map(mapping::toDto);
    }

    @Override
    public List<BuildingsDto> getAllBuildings() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public BuildingsDto update(Long id, UpdateBuildingsDto dto) {
        Buildings existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Building not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteBuilding(Long id) {
        dao.deleteById(id);
    }
}