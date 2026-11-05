package io.github.maxim.service;

import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;
import io.github.maxim.dto.mapper.BuildingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.service.serviceimpl.BuildingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuildingServiceImplTest {
    @Mock BuildingRepository repository;
    @Mock BuildingMapper mapper;
    @Mock Logger logger;
    @InjectMocks BuildingServiceImpl service;

    @Test void getAllBuildings_shouldUseBuildingRepositoryAndMapResults() {
        Building building = new Building();
        BuildingDto dto = new BuildingDto();
        when(repository.findAll()).thenReturn(List.of(building));
        when(mapper.toDto(building)).thenReturn(dto);
        assertEquals(List.of(dto), service.getAllBuildings());
        verify(repository).findAll();
        verify(mapper).toDto(building);
    }

    @Test void create_shouldMapSetTimestampSaveAndReturnDto() {
        CreateBuildingDto input = new CreateBuildingDto();
        Building entity = new Building();
        BuildingDto expected = new BuildingDto();
        when(mapper.toEntity(input)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        assertSame(expected, service.create(input));
        org.junit.jupiter.api.Assertions.assertNotNull(entity.getCreatedAt());
        verify(repository).save(entity);
        verify(mapper).toDto(entity);
    }

    @Test void getBuilding_shouldFindAndMapById() {
        Building entity = new Building();
        BuildingDto expected = new BuildingDto();
        when(repository.findById(io.github.maxim.TestIds.id(4))).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(expected);

        assertSame(expected, service.getBuilding(io.github.maxim.TestIds.id(4)));
        verify(repository).findById(io.github.maxim.TestIds.id(4));
        verify(mapper).toDto(entity);
    }

    @Test void update_shouldMutateAndSaveExistingBuilding() {
        Building entity = new Building();
        UpdateBuildingDto input = new UpdateBuildingDto();
        BuildingDto expected = new BuildingDto();
        when(repository.findById(io.github.maxim.TestIds.id(5))).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        assertSame(expected, service.update(io.github.maxim.TestIds.id(5), input));
        verify(mapper).updateEntityFromDto(input, entity);
        verify(repository).save(entity);
    }

    @Test void update_shouldFailWhenBuildingDoesNotExist() {
        when(repository.findById(io.github.maxim.TestIds.id(99))).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class,
                () -> service.update(io.github.maxim.TestIds.id(99), new UpdateBuildingDto()));
        verify(repository, never()).save(any());
    }

    @Test void deleteBuilding_shouldDeleteById() {
        when(repository.findById(io.github.maxim.TestIds.id(7))).thenReturn(Optional.of(new Building()));
        service.deleteBuilding(io.github.maxim.TestIds.id(7));
        verify(repository).findById(io.github.maxim.TestIds.id(7));
        verify(repository).deleteById(io.github.maxim.TestIds.id(7));
    }

    @Test void deleteBuilding_shouldFailWhenBuildingDoesNotExist() {
        when(repository.findById(io.github.maxim.TestIds.id(99))).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.deleteBuilding(io.github.maxim.TestIds.id(99)));
        verify(repository, never()).deleteById(any());
    }
}
