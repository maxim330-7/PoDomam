package io.github.maxim.dto;

import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BuildingsDto {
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