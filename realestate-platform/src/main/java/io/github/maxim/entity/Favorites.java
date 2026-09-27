package io.github.maxim.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Favorites {
    @NonNull
    private Long listingId;
    @NonNull
    private Long userId;
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}