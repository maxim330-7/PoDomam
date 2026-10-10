package io.github.maxim.dto;

import io.github.maxim.enums.ListingStatusType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateListingStatusHistoryDto {
    private Long updatedBy;
    private Long listingId;
    private ListingStatusType oldStatus;
    private ListingStatusType newStatus;
    private String description;
}