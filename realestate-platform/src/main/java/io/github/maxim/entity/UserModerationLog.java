package io.github.maxim.entity;

import io.github.maxim.enums.UserEventType;
import java.time.LocalDateTime;

public class UserModerationLog {
    private Long logId;
    private Long targetUser;
    private Long performedBy;
    private UserEventType eventType;
    private LocalDateTime eventAt;
    private String description;

    private UserModerationLog(Builder builder){
        this.logId = builder.logId;
        this.targetUser = builder.targetUser;
        this.performedBy = builder.performedBy;
        this.eventType = builder.eventType;
        this.eventAt = builder.eventAt;
        this.description = builder.description;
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

    public static class Builder {
        private Long logId;
        private final Long targetUser;
        private final Long performedBy;
        private final UserEventType eventType;
        private LocalDateTime eventAt = LocalDateTime.now();
        private String description;

        public Builder(Long targetUser, Long performedBy, UserEventType eventType){
            this.targetUser = targetUser;
            this.performedBy = performedBy;
            this.eventType = eventType;
        }

        public Builder logId(Long logId){this.logId = logId; return this;}
        public Builder eventAt(LocalDateTime eventAt){this.eventAt = eventAt; return this;}
        public Builder description(String description){this.description = description; return this;}

        public UserModerationLog build() {
            return new UserModerationLog(this);
        }
    }
}
