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
public class BlockedUser {
    private Long blockedByUserId;        // кто заблокировал
    private Long blockedUserId;   // кого заблокировали
    private LocalDateTime blockingAt;
}