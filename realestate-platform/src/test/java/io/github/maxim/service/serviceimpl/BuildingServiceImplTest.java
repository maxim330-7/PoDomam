package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.BuildingFilterDto;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;
import io.github.maxim.dto.mapper.BuildingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
//Класс тестов: проверяет зданий.
class BuildingServiceImplTest {
    private static final UUID BUILDING_ID = UUID.fromString("00000000-0000-0000-0000-000000000021");

    @Mock private GenericDao<Building, UUID> buildingDao;
    @Mock private BuildingRepository buildingRepository;
    @Mock private BuildingMapper mapper;
    @Mock private Logger logger;
    @InjectMocks private BuildingServiceImpl service;

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldSaveMappedBuildingAndReturnDto_whenInputIsValid() {
        // Arrange
        CreateBuildingDto input = new CreateBuildingDto();
        Building entity = new Building();
        BuildingDto expected = new BuildingDto();
        when(buildingRepository.findByAddress(null, null, null, null, null)).thenReturn(Optional.empty());
        when(mapper.toEntity(input)).thenReturn(entity);
        when(buildingDao.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        // Act
        BuildingDto result = service.create(input);

        // Assert
        assertSame(expected, result);
        verify(buildingDao).save(entity);
    }

    //Проверяет: создание записи при конфликте или повторной записи.
    @Test
    void create_shouldReturnExistingBuilding_whenAddressAlreadyExists() {
        // Arrange
        CreateBuildingDto input = new CreateBuildingDto();
        Building existing = new Building();
        BuildingDto expected = new BuildingDto();
        when(buildingRepository.findByAddress(null, null, null, null, null)).thenReturn(Optional.of(existing));
        when(mapper.toDto(existing)).thenReturn(expected);

        // Act
        BuildingDto result = service.create(input);

        // Assert
        assertSame(expected, result);
        verify(buildingDao, never()).save(org.mockito.ArgumentMatchers.any());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getBuilding_shouldReturnMappedBuilding_whenBuildingExists() {
        // Arrange
        Building entity = new Building();
        BuildingDto expected = new BuildingDto();
        when(buildingDao.find(BUILDING_ID)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        // Act
        BuildingDto result = service.getBuilding(BUILDING_ID);

        // Assert
        assertSame(expected, result);
        verify(buildingDao).find(BUILDING_ID);
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getBuilding_shouldThrowNotFound_whenBuildingDoesNotExist() {
        // Arrange
        when(buildingDao.find(BUILDING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getBuilding(BUILDING_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllBuildings_shouldMapAllSearchResults_whenBuildingsExist() {
        // Arrange
        BuildingFilterDto filter = new BuildingFilterDto();
        Building entity = new Building();
        BuildingDto expected = new BuildingDto();
        when(buildingRepository.search(filter, 0, 10)).thenReturn(List.of(entity));
        when(buildingRepository.countSearch(filter)).thenReturn(1L);
        when(mapper.toDto(entity)).thenReturn(expected);

        // Act
        PageResponse<BuildingDto> result = service.getAllBuildings(filter, 0, 10);

        // Assert
        assertEquals(List.of(expected), result.getContent());
        verify(buildingRepository).search(filter, 0, 10);
        verify(buildingRepository).countSearch(filter);
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldUpdateAndReturnBuilding_whenBuildingExists() {
        // Arrange
        UpdateBuildingDto input = new UpdateBuildingDto();
        Building existing = new Building();
        Building updated = new Building();
        BuildingDto expected = new BuildingDto();
        when(buildingDao.find(BUILDING_ID)).thenReturn(existing);
        when(buildingDao.update(existing)).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(expected);

        // Act
        BuildingDto result = service.update(BUILDING_ID, input);

        // Assert
        assertSame(expected, result);
        verify(mapper).updateEntityFromDto(input, existing);
        verify(buildingDao).update(existing);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void update_shouldThrowNotFound_whenBuildingDoesNotExist() {
        // Arrange
        when(buildingDao.find(BUILDING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(BUILDING_ID, new UpdateBuildingDto()));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(buildingDao, never()).update(org.mockito.ArgumentMatchers.any());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteBuilding_shouldDelete_whenBuildingExists() {
        // Arrange
        when(buildingDao.find(BUILDING_ID)).thenReturn(new Building());

        // Act
        service.deleteBuilding(BUILDING_ID);

        // Assert
        verify(buildingDao).delete(BUILDING_ID);
    }

    //Проверяет: удаление записи при отсутствии записи, ожидается 404.
    @Test
    void deleteBuilding_shouldThrowNotFound_whenBuildingDoesNotExist() {
        // Arrange
        when(buildingDao.find(BUILDING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.deleteBuilding(BUILDING_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(buildingDao, never()).delete(BUILDING_ID);
    }
}
