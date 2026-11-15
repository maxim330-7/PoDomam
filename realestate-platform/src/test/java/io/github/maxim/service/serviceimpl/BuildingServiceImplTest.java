package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.BuildingDto;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuildingServiceImplTest {
    private static final UUID BUILDING_ID = UUID.fromString("00000000-0000-0000-0000-000000000021");

    @Mock private GenericDao<Building, UUID> buildingDao;
    @Mock private BuildingMapper mapper;
    @Mock private Logger logger;
    @InjectMocks private BuildingServiceImpl service;

    @Test
    void create_shouldSaveMappedBuildingAndReturnDto_whenInputIsValid() {
        // Arrange
        CreateBuildingDto input = new CreateBuildingDto();
        Building entity = new Building();
        BuildingDto expected = new BuildingDto();
        when(mapper.toEntity(input)).thenReturn(entity);
        when(buildingDao.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        // Act
        BuildingDto result = service.create(input);

        // Assert
        assertSame(expected, result);
        verify(buildingDao).save(entity);
    }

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

    @Test
    void getBuilding_shouldThrowNotFound_whenBuildingDoesNotExist() {
        // Arrange
        when(buildingDao.find(BUILDING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getBuilding(BUILDING_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    @Test
    void getAllBuildings_shouldMapAllDaoResults_whenBuildingsExist() {
        // Arrange
        Building entity = new Building();
        BuildingDto expected = new BuildingDto();
        when(buildingDao.findAll()).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(expected);

        // Act
        List<BuildingDto> result = service.getAllBuildings();

        // Assert
        assertEquals(List.of(expected), result);
        verify(buildingDao).findAll();
    }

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

    @Test
    void deleteBuilding_shouldDelete_whenBuildingExists() {
        // Arrange
        when(buildingDao.find(BUILDING_ID)).thenReturn(new Building());

        // Act
        service.deleteBuilding(BUILDING_ID);

        // Assert
        verify(buildingDao).delete(BUILDING_ID);
    }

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
