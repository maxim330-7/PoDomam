package io.github.maxim.dto;

import io.github.maxim.enums.UserEventType;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserModerationLogDto {
    private Long logId;
    private Long targetUser;
    private Long performedBy;
    private UserEventType eventType;
    private LocalDateTime eventAt;
    private String description;
}
