package io.github.maxim.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class MLPriceFeaturesDto {
    private Boolean isRent;
    private String propertyType;
    private Integer rooms;
    private BigDecimal livingArea;
    private BigDecimal kitchenArea;
    private Integer floor;
    private Integer totalFloors;
    private Integer apartmentType;
    private Integer region;
    private Integer renovationCosmetic;
    private Integer renovationEuropean;
    private Integer renovationDesigner;
    private Integer renovationNone;
}
