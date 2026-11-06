package io.github.maxim.converter;


import io.github.maxim.enums.RoleType;
import jakarta.persistence.Converter;

@Converter
public class RoleTypeConverter extends IdEnumConverter<RoleType> {
    public RoleTypeConverter() {
        super(RoleType.class);
    }
}