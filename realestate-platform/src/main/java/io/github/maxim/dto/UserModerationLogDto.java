package io.github.maxim.dto;

import io.github.maxim.enums.UserEventType;
import java.time.LocalDateTime;

public class UserModerationLogDto {
    private Long logId;
    private Long targetUser;
    private Long performedBy;
    private UserEventType eventType;
    private LocalDateTime eventAt;
    private String description;

    public UserModerationLogDto() {
    }

    public Long getLogId() {
        return logId;
    }
    public void setLogId(Long logId) {
        this.logId = logId;
    }
    public Long getTargetUser() {
        return targetUser;
    }
    public void setTargetUser(Long targetUser) {
        this.targetUser = targetUser;
    }
    public Long getPerformedBy() {
        return performedBy;
    }
    public void setPerformedBy(Long performedBy) {
        this.performedBy = performedBy;
    }
    public UserEventType getEventType() {
        return eventType;
    }
    public void setEventType(UserEventType eventType) {
        this.eventType = eventType;
    }
    public LocalDateTime getEventAt() {
        return eventAt;
    }
    public void setEventAt(LocalDateTime eventAt) {
        this.eventAt = eventAt;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
}
