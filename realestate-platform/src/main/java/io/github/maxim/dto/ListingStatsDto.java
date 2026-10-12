package io.github.maxim.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListingStatsDto {
    private Long listingId;
    private Long impressions;
    private Long views;
    private LocalDateTime updatedAt;
}