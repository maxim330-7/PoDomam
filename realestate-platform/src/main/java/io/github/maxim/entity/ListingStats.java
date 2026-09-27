package io.github.maxim.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ListingStats {
    @NonNull
    private Long listingId; // PK = FK на listings, как и BusinessProfiles на users
    @Builder.Default
    private Long impressions = 0L;
    @Builder.Default
    private Long views = 0L;
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}