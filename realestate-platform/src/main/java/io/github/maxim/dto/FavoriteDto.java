package io.github.maxim.dto;

import java.util.UUID;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteDto {
    private UUID listingId;
    private UUID userId;
    private LocalDateTime createdAt;
}