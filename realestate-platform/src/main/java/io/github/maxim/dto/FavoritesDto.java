package io.github.maxim.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class FavoritesDto {
    private Long listingId;
    private Long userId;
    private LocalDateTime createdAt;
}