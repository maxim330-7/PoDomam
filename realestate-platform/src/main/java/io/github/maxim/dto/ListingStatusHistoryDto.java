package io.github.maxim.dto;

import io.github.maxim.enums.ListingStatusType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ListingStatusHistoryDto {
    private Long logId;
    private Long updatedBy;
    private Long listingId;
    private ListingStatusType oldStatus;
    private ListingStatusType newStatus;
    private LocalDateTime updatedAt;
    private String description;
}