package io.github.maxim.entity;

import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Building {
    private Long buildingId;
    private WallMaterialType wallMaterial;
    private Integer floorsTotal;
    private Integer yearBuilt;
    private String country;
    private String region;
    private String locality;
    private String street;
    private String houseNumber;
    private ElevatorType elevator;
    private ParkingType parking;
    private LocalDateTime createdAt;
}