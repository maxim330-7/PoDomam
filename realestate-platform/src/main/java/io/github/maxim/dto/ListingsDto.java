package io.github.maxim.dto;

import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ListingsDto {
    private Long listingId;
    private Long sellerId;
    private Long buildingId;
    private String title;
    private String description;
    private BigDecimal price;
    private Boolean isPrimaryMarket;
    private Boolean isRent;
    private BigDecimal totalArea;
    private BigDecimal livingArea;
    private BigDecimal kitchenArea;
    private String addressDetails;
    private RenovationType renovation;
    private PropertyType propertyType;
    private Integer floor;
    private Integer numberOfRooms;
    private ListingStatusType status;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
    private Long deletedBy;
}