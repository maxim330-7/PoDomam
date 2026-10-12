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
public class BlockedUserDto {
    private Long blockedByUserId;
    private Long blockedUserId;
    private LocalDateTime blockingAt;
}