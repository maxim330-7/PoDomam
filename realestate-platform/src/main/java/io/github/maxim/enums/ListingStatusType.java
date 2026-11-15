package io.github.maxim.enums;

import lombok.Getter;

@Getter
public enum ListingStatusType implements HasId {
    DRAFT(1L),
    MODERATION(2L),
    ACTIVE(3L),
    HIDDEN(4L),
    BLOCKED(5L);

    private final Long id;

    ListingStatusType(Long id) {
        this.id = id;
    }
}