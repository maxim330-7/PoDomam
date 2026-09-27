package io.github.maxim.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BlockingUsers {
    @NonNull
    private Long userId;        // кто заблокировал
    @NonNull
    private Long userBlockId;   // кого заблокировали
    @Builder.Default
    private LocalDateTime blockingAt = LocalDateTime.now();
}