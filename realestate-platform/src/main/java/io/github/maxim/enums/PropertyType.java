package io.github.maxim.enums;

import lombok.Getter;

@Getter
public enum PropertyType {
    APARTMENT(1L, "Квартира"),
    ROOM(2L, "Комната"),
    HOUSE(3L, "Дом"),
    TOWNHOUSE(4L, "Таунхаус");

    private final Long id;
    private final String label;

    PropertyType(Long id, String label) {
        this.id = id;
        this.label = label;
    }

    public static PropertyType fromId(Long id) {
        if (id == null) return null;
        for (PropertyType type : values()) {
            if (type.id.equals(id)) return type;
        }
        throw new IllegalArgumentException("Unknown PropertyType id: " + id);
    }
}