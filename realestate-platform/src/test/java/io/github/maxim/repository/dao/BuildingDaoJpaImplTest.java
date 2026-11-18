package io.github.maxim.repository.dao;

import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.controller.IntegrationTestContextInitializer;
import io.github.maxim.dto.BuildingFilterDto;
import io.github.maxim.entity.Building;
import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.GenericDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestJpaConfig.class, initializers = IntegrationTestContextInitializer.class)
@TestPropertySource(properties = "encryption.key=unit-test-key-16")
@Transactional
//Класс тестов: проверяет зданий.
class BuildingDaoJpaImplTest {
    @Autowired private BuildingRepository buildingRepository;
    @Autowired private GenericDao<Building, UUID> buildingDao;
    @PersistenceContext private EntityManager entityManager;

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void search_shouldFilterByLocality_whenProvided() {
        // Arrange
        buildingDao.save(building("Москва", 12, 2005));
        buildingDao.save(building("Тула", 8, 1998));
        BuildingFilterDto filter = new BuildingFilterDto();
        filter.setLocality("МОСК");
        entityManager.flush();

        // Act
        List<Building> result = buildingRepository.search(filter, 0, 20);

        // Assert
        assertEquals(List.of("Москва"), result.stream().map(Building::getLocality).toList());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void search_shouldFilterByFloorRange_whenMinimumAndMaximumProvided() {
        // Arrange
        buildingDao.save(building("Москва", 5, 2000));
        buildingDao.save(building("Тула", 9, 2001));
        buildingDao.save(building("Казань", 15, 2002));
        BuildingFilterDto filter = new BuildingFilterDto();
        filter.setMinFloorsTotal(8);
        filter.setMaxFloorsTotal(10);
        entityManager.flush();

        // Act
        List<Building> result = buildingRepository.search(filter, 0, 20);

        // Assert
        assertEquals(List.of(9), result.stream().map(Building::getFloorsTotal).toList());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void search_shouldSortByYearBuiltAscending_whenRequested() {
        // Arrange
        buildingDao.save(building("Москва", 9, 2010));
        buildingDao.save(building("Тула", 9, 1990));
        buildingDao.save(building("Казань", 9, 2000));
        BuildingFilterDto filter = new BuildingFilterDto();
        filter.setSortBy("year_asc");
        entityManager.flush();

        // Act
        List<Building> result = buildingRepository.search(filter, 0, 20);

        // Assert
        assertEquals(List.of(1990, 2000, 2010), result.stream().map(Building::getYearBuilt).toList());
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void countSearch_shouldCountBuildingsMatchingFilters_whenFilterProvided() {
        // Arrange
        buildingDao.save(building("Москва", 9, 2000));
        buildingDao.save(building("Тула", 9, 2000));
        BuildingFilterDto filter = new BuildingFilterDto();
        filter.setLocality("Москва");
        entityManager.flush();

        // Act
        long result = buildingRepository.countSearch(filter);

        // Assert
        assertEquals(1L, result);
    }

    private Building building(String locality, int floors, int yearBuilt) {
        Building building = new Building();
        building.setWallMaterial(WallMaterialType.BRICK);
        building.setFloorsTotal(floors);
        building.setYearBuilt(yearBuilt);
        building.setCountry("Россия");
        building.setRegion("Московская область");
        building.setLocality(locality);
        building.setStreet("Тверская");
        building.setHouseNumber("12");
        building.setElevator(ElevatorType.NONE);
        building.setParking(ParkingType.NONE);
        building.setCreatedAt(LocalDateTime.now());
        return building;
    }
}
