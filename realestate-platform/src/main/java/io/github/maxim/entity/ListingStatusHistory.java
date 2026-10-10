package io.github.maxim.entity;

import io.github.maxim.enums.ListingStatusType;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListingStatusHistory {
    private Long logId;
    private Long updatedBy;
    private Long listingId;
    private ListingStatusType oldStatus;
    private ListingStatusType newStatus;
    private LocalDateTime updatedAt;
    private String description;
}