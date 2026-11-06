package io.github.maxim.dto;

import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBuildingDto {
    @NotNull
    private WallMaterialType wallMaterial;
    @NotNull
    private Integer floorsTotal;
    private Integer yearBuilt;
    @NotNull
    private String country;
    @NotNull
    private String region;
    @NotNull
    private String locality;
    @NotNull
    private String street;
    @NotNull
    private String houseNumber;
    private ElevatorType elevator;
    private ParkingType parking;
}