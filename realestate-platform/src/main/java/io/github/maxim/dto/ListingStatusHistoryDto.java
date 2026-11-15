package io.github.maxim.dto;

import java.util.UUID;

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
public class ListingStatusHistoryDto {
    private UUID logId;
    private UUID updatedBy;
    private UUID listingId;
    private ListingStatusType oldStatus;
    private ListingStatusType newStatus;
    private LocalDateTime updatedAt;
    private String description;
}