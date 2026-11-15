package io.github.maxim.dto.mapper;

import io.github.maxim.dto.BuildingDto;
import io.github.maxim.dto.CreateBuildingDto;
import io.github.maxim.dto.UpdateBuildingDto;
import io.github.maxim.entity.Building;
import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BuildingMapper {

    default BuildingDto toDto(Building e) {
        if (e == null) return null;
        BuildingDto dto = new BuildingDto();
        dto.setBuildingId(e.getBuildingId());
        dto.setWallMaterial(e.getWallMaterial());
        dto.setFloorsTotal(e.getFloorsTotal());
        dto.setYearBuilt(e.getYearBuilt());
        dto.setCountry(e.getCountry());
        dto.setRegion(e.getRegion());
        dto.setLocality(e.getLocality());
        dto.setStreet(e.getStreet());
        dto.setHouseNumber(e.getHouseNumber());
        dto.setElevator(e.getElevator());
        dto.setParking(e.getParking());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }

    default Building toEntity(CreateBuildingDto dto) {
        if (dto == null) return null;
        Building building = new Building();
        building.setWallMaterial(dto.getWallMaterial());
        building.setFloorsTotal(dto.getFloorsTotal());
        building.setYearBuilt(dto.getYearBuilt());
        building.setCountry(dto.getCountry());
        building.setRegion(dto.getRegion());
        building.setLocality(dto.getLocality());
        building.setStreet(dto.getStreet());
        building.setHouseNumber(dto.getHouseNumber());
        building.setElevator(dto.getElevator() != null ? dto.getElevator() : ElevatorType.NONE);
        building.setParking(dto.getParking() != null ? dto.getParking() : ParkingType.NONE);
        return building;
    }

    default void updateEntityFromDto(UpdateBuildingDto dto, Building entity) {
        if (dto.getWallMaterial() != null) entity.setWallMaterial(dto.getWallMaterial());
        if (dto.getFloorsTotal() != null)  entity.setFloorsTotal(dto.getFloorsTotal());
        if (dto.getYearBuilt() != null)    entity.setYearBuilt(dto.getYearBuilt());
        if (dto.getCountry() != null)      entity.setCountry(dto.getCountry());
        if (dto.getRegion() != null)       entity.setRegion(dto.getRegion());
        if (dto.getLocality() != null)     entity.setLocality(dto.getLocality());
        if (dto.getStreet() != null)       entity.setStreet(dto.getStreet());
        if (dto.getHouseNumber() != null)  entity.setHouseNumber(dto.getHouseNumber());
        if (dto.getElevator() != null)     entity.setElevator(dto.getElevator());
        if (dto.getParking() != null)      entity.setParking(dto.getParking());
    }
}