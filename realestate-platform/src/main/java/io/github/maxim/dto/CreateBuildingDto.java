package io.github.maxim.dto;

import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateBuildingDto {
    @NotNull
    private WallMaterialType wallMaterial;
    @NotNull(message = "Укажите количество этажей")
    @Positive(message = "Количество этажей должно быть положительным")
    private Integer floorsTotal;
    private Integer yearBuilt;
    @NotBlank(message = "Укажите страну")
    private String country;
    @NotBlank(message = "Укажите регион")
    private String region;
    @NotBlank(message = "Укажите населенный пункт")
    private String locality;
    @NotBlank(message = "Укажите улицу")
    private String street;
    @NotBlank(message = "Укажите номер дома")
    private String houseNumber;
    private ElevatorType elevator;
    private ParkingType parking;
}