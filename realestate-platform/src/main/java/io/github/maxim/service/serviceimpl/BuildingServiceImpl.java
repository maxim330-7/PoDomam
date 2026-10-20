package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;
import io.github.maxim.dto.mapper.BuildingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.service.BuildingService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BuildingServiceImpl implements BuildingService {

    private final BuildingRepository dao;
    private final BuildingMapper mapping;

    @Autowired
    public BuildingServiceImpl(BuildingRepository dao, BuildingMapper mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    @Transactional
    public BuildingDto create(CreateBuildingDto dto) {
        Building entity = mapping.toEntity(dto);
        entity.setCreatedAt(LocalDateTime.now());
        Building saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public BuildingDto getBuilding(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Building not found: id=" + id));
    }

    @Override
    @Transactional
    public List<BuildingDto> getAllBuildings() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public BuildingDto update(Long id, UpdateBuildingDto dto) {
        Building existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Building not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteBuilding(Long id) {
        dao.deleteById(id);
    }
}