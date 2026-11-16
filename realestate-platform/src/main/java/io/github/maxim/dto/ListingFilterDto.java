package io.github.maxim.dto;


import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import io.github.maxim.enums.WallMaterialType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Set;


@Getter
@Setter
public class ListingFilterDto {
    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    // 1. Тип объекта
    private PropertyType propertyType;

    // 2. Количество комнат (набор)
    private Set<Integer> numberOfRooms;

    // 3. Площадь
    private BigDecimal minTotalArea;
    private BigDecimal maxTotalArea;
    private BigDecimal minLivingArea;
    private BigDecimal maxLivingArea;
    private BigDecimal minKitchenArea;
    private BigDecimal maxKitchenArea;

    // 4. Ремонт
    private RenovationType renovation;

    // 5. Парковка (Building)
    private ParkingType parking;

    // 6. Лифт (Building)
    private ElevatorType elevator;

    // 7. Тип дома (Building)
    private WallMaterialType wallMaterial;

    // Например: "price_asc", "price_desc", "area_desc", "createdAt_desc"
    private String sortBy = "createdAt_desc";
}