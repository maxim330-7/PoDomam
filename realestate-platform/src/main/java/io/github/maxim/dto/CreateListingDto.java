package io.github.maxim.dto;

import java.util.UUID;

import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateListingDto {
    @NotNull
    private UUID sellerId;
    @NotNull
    private UUID buildingId;
    private String title;
    private String description;
    private BigDecimal price;
    private Boolean isPrimaryMarket;
    private Boolean isRent;
    private BigDecimal totalArea;
    private BigDecimal livingArea;
    private BigDecimal kitchenArea;
    private String addressDetails;
    @NotNull
    private RenovationType renovation;
    @NotNull
    private PropertyType propertyType;
    private Integer floor;
    private Integer numberOfRooms;
}