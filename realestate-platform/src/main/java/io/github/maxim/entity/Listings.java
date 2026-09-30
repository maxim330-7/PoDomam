package io.github.maxim.entity;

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
public class Listings {

    private Long listingId;

    @NonNull
    private Long sellerId;

    @NonNull
    private Long buildingId;

    private String title;

    private String description;

    private BigDecimal price;

    @Builder.Default
    private Boolean isPrimaryMarket = false;

    @Builder.Default
    private Boolean isRent = false;

    private BigDecimal totalArea;

    private BigDecimal livingArea;

    private BigDecimal kitchenArea;

    private String addressDetails;

    @NonNull
    private RenovationType renovation;

    @NonNull
    private PropertyType propertyType;

    private Integer floor;

    private Integer numberOfRooms;

    @Builder.Default
    private ListingStatusType status = ListingStatusType.DRAFT;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime deletedAt;

    private Long deletedBy;

    @Override
    public String toString() {
        return "Listings{" +
                "listingId=" + listingId +
                ", sellerId=" + sellerId +
                ", buildingId=" + buildingId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", isPrimaryMarket=" + isPrimaryMarket +
                ", isRent=" + isRent +
                ", totalArea=" + totalArea +
                ", livingArea=" + livingArea +
                ", kitchenArea=" + kitchenArea +
                ", addressDetails='" + addressDetails + '\'' +
                ", renovation=" + renovation +
                ", propertyType=" + propertyType +
                ", floor=" + floor +
                ", numberOfRooms=" + numberOfRooms +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", deletedAt=" + deletedAt +
                ", deletedBy=" + deletedBy +
                '}';
    }
}