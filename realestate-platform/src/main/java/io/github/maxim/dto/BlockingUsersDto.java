package io.github.maxim.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BlockingUsersDto {
    private Long userId;
    private Long userBlockId;
    private LocalDateTime blockingAt;
}