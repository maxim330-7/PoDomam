package io.github.maxim.dto;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ListingStatsDto {
    private Long listingId;
    private Long impressions;
    private Long views;
    private LocalDateTime updatedAt;
    private Double ctr;
    private Long responses;
    private Long favoriteCount;
}