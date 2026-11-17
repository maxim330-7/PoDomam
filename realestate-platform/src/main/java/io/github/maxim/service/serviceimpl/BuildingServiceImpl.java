package io.github.maxim.service.serviceimpl;

import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.BuildingFilterDto;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;
import io.github.maxim.dto.mapper.BuildingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.service.BuildingService;
import io.github.maxim.util.Pagination;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BuildingServiceImpl implements BuildingService {

    private final GenericDao<Building, UUID> dao;
    private final BuildingRepository buildingRepository;
    private final BuildingMapper mapping;
    private final Logger logger;

    @Autowired
    public BuildingServiceImpl(GenericDao<Building, UUID> dao, BuildingRepository buildingRepository,
                               BuildingMapper mapping, Logger logger) {
        this.dao = dao;
        this.buildingRepository = buildingRepository;
        this.mapping = mapping;
        this.logger = logger;
    }

    @Override
    @Transactional
    public BuildingDto create(CreateBuildingDto dto) {
        Optional<Building> existing = buildingRepository.findByAddress(
                dto.getCountry(), dto.getRegion(), dto.getLocality(), dto.getStreet(), dto.getHouseNumber());
        if (existing.isPresent()) {
            logger.info("Returning existing building for address: {}, {}, {}, {}",
                    dto.getCountry(), dto.getLocality(), dto.getStreet(), dto.getHouseNumber());
            return mapping.toDto(existing.get());
        }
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
    public PageResponse<BuildingDto> getAllBuildings(BuildingFilterDto filter, int page, int size) {
        if (filter.getMinFloorsTotal() != null && filter.getMaxFloorsTotal() != null
                && filter.getMinFloorsTotal() > filter.getMaxFloorsTotal()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST",
                    "minFloorsTotal cannot be greater than maxFloorsTotal");
        }
        if (filter.getMinYearBuilt() != null && filter.getMaxYearBuilt() != null
                && filter.getMinYearBuilt() > filter.getMaxYearBuilt()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST",
                    "minYearBuilt cannot be greater than maxYearBuilt");
        }
        int offset = Pagination.offset(page, size);
        List<Building> results = buildingRepository.search(filter, offset, size);
        long total = buildingRepository.countSearch(filter);
        List<BuildingDto> buildings = results.stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} buildings for page {} of {}", buildings.size(), page, total);
        return new PageResponse<>(buildings, page, size, total);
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
