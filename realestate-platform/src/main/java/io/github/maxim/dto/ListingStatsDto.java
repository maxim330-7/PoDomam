package io.github.maxim.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ListingStatsDto {
    private Long listingId;
    private Long impressions;
    private Long views;
    private LocalDateTime updatedAt;
}