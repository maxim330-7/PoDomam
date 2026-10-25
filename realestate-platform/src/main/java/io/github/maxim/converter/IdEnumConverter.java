package io.github.maxim.converter;

import io.github.maxim.enums.HasId;
import jakarta.persistence.AttributeConverter;

public abstract class IdEnumConverter<E extends Enum<E> & HasId>
        implements AttributeConverter<E, Long> {

    private final Class<E> type;

    protected IdEnumConverter(Class<E> type) {
        this.type = type;
    }

    @Override
    public Long convertToDatabaseColumn(E attribute) {
        return attribute == null ? null : attribute.getId();
    }

    @Override
    public E convertToEntityAttribute(Long dbData) {
        if (dbData == null) return null;
        for (E constant : type.getEnumConstants()) {
            if (constant.getId().equals(dbData)) return constant;
        }
        throw new IllegalArgumentException("Unknown " + type.getSimpleName() + " id: " + dbData);
    }
}