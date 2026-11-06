package io.github.maxim.converter;

import io.github.maxim.enums.UserEventType;
import jakarta.persistence.Converter;

@Converter
public class UserEventTypeConverter extends IdEnumConverter<UserEventType> {
    public UserEventTypeConverter() { super(UserEventType.class); }
}