package io.github.maxim.entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListingStats {
    private Long listingId;
    private Long impressions;
    private Long views;
    private LocalDateTime updatedAt;
}