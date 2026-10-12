package io.github.maxim.entity;

import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Listing {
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
    private ListingStatusType status = ListingStatusType.DRAFT;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime deletedAt;
    private Long deletedBy;
}