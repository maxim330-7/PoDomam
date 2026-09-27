package io.github.maxim.entity;

import io.github.maxim.enums.ListingStatusType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ListingStatusHistory {

    private Long logId;

    private Long updatedBy;

    private Long listingId;

    @NonNull
    private ListingStatusType oldStatus;

    @NonNull
    private ListingStatusType newStatus;

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    private String description;
}