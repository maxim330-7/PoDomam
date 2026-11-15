package io.github.maxim.converter;

import io.github.maxim.enums.ListingStatusType;
import jakarta.persistence.Converter;

@Converter
public class ListingStatusTypeConverter extends IdEnumConverter<ListingStatusType> {
    public ListingStatusTypeConverter() {
        super(ListingStatusType.class);
    }
}