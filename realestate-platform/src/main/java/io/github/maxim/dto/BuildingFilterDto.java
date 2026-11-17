package io.github.maxim.dto;

import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BuildingFilterDto {
    private String country;
    private String region;
    private String locality;
    private String street;
    private String houseNumber;
    private WallMaterialType wallMaterial;
    private ElevatorType elevator;
    private ParkingType parking;
    private Integer minFloorsTotal;
    private Integer maxFloorsTotal;
    private Integer minYearBuilt;
    private Integer maxYearBuilt;
    private String sortBy = "createdAt_desc";
}
