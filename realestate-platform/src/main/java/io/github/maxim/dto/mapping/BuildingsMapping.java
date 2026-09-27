package io.github.maxim.dto.mapping;

import io.github.maxim.dto.BuildingsDto;
import io.github.maxim.dto.CreateBuildingsDto;
import io.github.maxim.dto.UpdateBuildingsDto;
import io.github.maxim.entity.Buildings;
import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BuildingsMapping {

    default BuildingsDto toDto(Buildings e) {
        if (e == null) return null;
        return BuildingsDto.builder()
                .buildingId(e.getBuildingId())
                .wallMaterial(e.getWallMaterial())
                .floorsTotal(e.getFloorsTotal())
                .yearBuilt(e.getYearBuilt())
                .country(e.getCountry())
                .region(e.getRegion())
                .locality(e.getLocality())
                .street(e.getStreet())
                .houseNumber(e.getHouseNumber())
                .elevator(e.getElevator())
                .parking(e.getParking())
                .createdAt(e.getCreatedAt())
                .build();
    }

    default Buildings toEntity(CreateBuildingsDto dto) {
        if (dto == null) return null;
        return Buildings.builder()
                .wallMaterial(dto.getWallMaterial())
                .floorsTotal(dto.getFloorsTotal())
                .yearBuilt(dto.getYearBuilt())
                .country(dto.getCountry())
                .region(dto.getRegion())
                .locality(dto.getLocality())
                .street(dto.getStreet())
                .houseNumber(dto.getHouseNumber())
                .elevator(dto.getElevator() != null ? dto.getElevator() : ElevatorType.NONE)
                .parking(dto.getParking() != null ? dto.getParking() : ParkingType.NONE)
                .build();
    }

    default void updateEntityFromDto(UpdateBuildingsDto dto, Buildings entity) {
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