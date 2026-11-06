package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;
import io.github.maxim.dto.mapper.BuildingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.service.BuildingService;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BuildingServiceImpl implements BuildingService {

    private final GenericDao<Building, UUID> dao;
    private final BuildingMapper mapping;
    private final Logger logger;

    @Autowired
    public BuildingServiceImpl(GenericDao<Building, UUID> dao, BuildingMapper mapping, Logger logger) {
        this.dao = dao;
        this.mapping = mapping;
        this.logger = logger;
    }

    @Override
    @Transactional
    public BuildingDto create(CreateBuildingDto dto) {
        Building entity = mapping.toEntity(dto);
        entity.setCreatedAt(LocalDateTime.now());
        Building saved = dao.save(entity);
        logger.info("Building created: buildingId={}, address={}, {}, {}",
                saved.getBuildingId(), saved.getCountry(), saved.getLocality(), saved.getStreet());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public BuildingDto getBuilding(UUID id) {
        Building building = dao.find(id);
        if (building == null) {
                    logger.warn("Building not found: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Building not found: id=" + id);
        }
        return mapping.toDto(building);
    }

    @Override
    @Transactional
    public List<BuildingDto> getAllBuildings() {
        List<BuildingDto> buildings = dao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} buildings", buildings.size());
        return buildings;
    }

    @Override
    @Transactional
    public BuildingDto update(UUID id, UpdateBuildingDto dto) {
        Building existing = dao.find(id);
        if (existing == null) {
                    logger.warn("Building not found for update: id={}", id);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Building not found: id=" + id);
        }
        mapping.updateEntityFromDto(dto, existing);
        BuildingDto result = mapping.toDto(dao.update(existing));
        logger.info("Building updated: id={}", id);
        return result;
    }

    @Override
    @Transactional
    public void deleteBuilding(UUID id) {
        Building building = dao.find(id);
        if (building == null) {
            logger.warn("Building not found for deletion: id={}", id);
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Building not found: id=" + id);
        }
        dao.delete(id);
        logger.info("Building deleted: id={}", id);
    }
}
