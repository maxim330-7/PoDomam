package io.github.maxim.enums;

import lombok.Getter;

@Getter
public enum ListingStatusType {
    DRAFT(1L, "Черновик"),
    MODERATION(2L, "Модерация"),
    ACTIVE(3L, "Активно"),
    HIDDEN(4L, "Скрыто"),
    BLOCKED(5L, "Заблокированно");

    private final Long id;
    private final String label;

    ListingStatusType(Long id, String label) {
        this.id = id;
        this.label = label;
    }

    public static ListingStatusType fromId(Long id){
        if (id == null) return null;
        for (ListingStatusType type: values()){
            if (type.id.equals(id)) return type;
        }
        throw new IllegalArgumentException("Unknown PropertyType id: " + id);
    }
}