package io.github.maxim.enums;

import lombok.Getter;

@Getter
public enum UserEventType implements HasId {
    BLOCKED(1L), UNBLOCKED(2L), DELETED(3L), RESTORED(4L);

    private final Long id;
    UserEventType(Long id) {
        this.id = id;
    }
}

