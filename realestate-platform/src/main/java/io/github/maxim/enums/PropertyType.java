package io.github.maxim.enums;

import lombok.Getter;

@Getter
public enum PropertyType implements HasId {
    APARTMENT(1L),
    ROOM(2L),
    HOUSE(3L),
    TOWNHOUSE(4L);

    private final Long id;

    PropertyType(Long id) {
        this.id = id;
    }
}