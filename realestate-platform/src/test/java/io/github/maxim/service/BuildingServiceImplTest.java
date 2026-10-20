package io.github.maxim.service;

import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.mapper.BuildingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.service.serviceimpl.BuildingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuildingServiceImplTest {
    @Mock BuildingRepository repository;
    @Mock BuildingMapper mapper;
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

    @Test void deleteBuilding_shouldDeleteById() {
        service.deleteBuilding(7L);
        verify(repository).deleteById(7L);
    }
}
