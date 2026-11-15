package io.github.maxim.dto;

import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBuildingDto {
    private WallMaterialType wallMaterial;
    @Positive(message="Укажите количество этажей") private Integer floorsTotal;
    @Min(value=1800) private Integer yearBuilt;
    @Size(max=128) private String country;
    @Size(max=128) private String region;
    @Size(max=128) private String locality;
    @Size(max=128) private String street;
    @Size(max=16)  private String houseNumber;
    private ElevatorType elevator;
    private ParkingType parking;
}