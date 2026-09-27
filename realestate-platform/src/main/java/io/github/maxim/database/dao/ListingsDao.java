package io.github.maxim.database.dao;

import io.github.maxim.database.ListingsDatabase;
import io.github.maxim.entity.Listings;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

@Component
public class ListingsDao implements ListingsDatabase {

    private final Map<Long, Listings> listingsMap = new HashMap<>();
    private long nextId = 1L;

    public ListingsDao() {
        Listings listing1 = Listings.builder()
                .sellerId(1L)
                .buildingId(1L)
                .title("2-к квартира, 60 м², 5/9 эт.")
                .description("Уютная квартира рядом с метро")
                .price(new BigDecimal("12500000.00"))
                .isPrimaryMarket(false)
                .isRent(false)
                .totalArea(new BigDecimal("60.00"))
                .livingArea(new BigDecimal("40.00"))
                .kitchenArea(new BigDecimal("10.00"))
                .addressDetails("кв. 42")
                .renovation(RenovationType.EURO)
                .propertyType(PropertyType.APARTMENT)
                .floor(5)
                .numberOfRooms(2)
                .status(ListingStatusType.ACTIVE)
                .build();

        Listings listing2 = Listings.builder()
                .sellerId(2L)
                .buildingId(2L)
                .title("3-к квартира, 85 м², 12/25 эт.")
                .description("Панорамный вид, новый дом")
                .price(new BigDecimal("25000000.00"))
                .isPrimaryMarket(true)
                .isRent(false)
                .totalArea(new BigDecimal("85.00"))
                .livingArea(new BigDecimal("55.00"))
                .kitchenArea(new BigDecimal("15.00"))
                .addressDetails("кв. 120")
                .renovation(RenovationType.DESIGNER)
                .propertyType(PropertyType.APARTMENT)
                .floor(12)
                .numberOfRooms(3)
                .status(ListingStatusType.DRAFT)
                .build();

        save(listing1);
        save(listing2);
    }

    @Override
    public Listings save(Listings entity) {
        if (entity.getListingId() == null) {
            entity.setListingId(nextId++);
        } else if (entity.getListingId() >= nextId) {
            nextId = entity.getListingId() + 1;
        }
        listingsMap.put(entity.getListingId(), entity);
        return entity;
    }

    @Override
    public Optional<Listings> findById(Long id) {
        return Optional.ofNullable(listingsMap.get(id));
    }

    @Override
    public List<Listings> findAll() {
        return new ArrayList<>(listingsMap.values());
    }

    @Override
    public void deleteById(Long id) {
        listingsMap.remove(id);
    }
}