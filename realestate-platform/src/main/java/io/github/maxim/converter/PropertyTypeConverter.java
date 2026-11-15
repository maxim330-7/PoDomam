package io.github.maxim.converter;

import io.github.maxim.enums.PropertyType;
import jakarta.persistence.Converter;

@Converter
public class PropertyTypeConverter extends IdEnumConverter<PropertyType> {
    public PropertyTypeConverter() {
        super(PropertyType.class);
    }
}