package io.github.maxim.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "blocking_users")
public class BlockedUser {

    @EmbeddedId
    private BlockedUserId id;

    @Column(name = "blocking_at", nullable = false)
    private LocalDateTime blockingAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("blockedByUserId")
    @JoinColumn(name = "blocked_by_user_id")
    private User blockedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("blockedUserId")
    @JoinColumn(name = "blocked_user_id")
    private User blocked;

    @Embeddable
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class BlockedUserId implements Serializable {
        @Column(name = "blocked_by_user_id")
        private UUID blockedByUserId;
        @Column(name = "blocked_user_id")
        private UUID blockedUserId;
    }
}