package io.github.maxim.database.dao;

import io.github.maxim.database.ListingRepository;
import io.github.maxim.entity.Listing;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ListingRepositoryImpl implements ListingRepository {

    private final Map<Long, Listing> listingsMap = new HashMap<>();
    private long nextId = 1L;

    public ListingRepositoryImpl() {
        Listing listing1 = new Listing();
        listing1.setSellerId(1L);
        listing1.setBuildingId(1L);
        listing1.setTitle("2-к квартира, 60 м², 5/9 эт.");
        listing1.setDescription("Уютная квартира рядом с метро");
        listing1.setPrice(new BigDecimal("12500000.00"));
        listing1.setIsPrimaryMarket(false);
        listing1.setIsRent(false);
        listing1.setTotalArea(new BigDecimal("60.00"));
        listing1.setLivingArea(new BigDecimal("40.00"));
        listing1.setKitchenArea(new BigDecimal("10.00"));
        listing1.setAddressDetails("кв. 42");
        listing1.setRenovation(RenovationType.EURO);
        listing1.setPropertyType(PropertyType.APARTMENT);
        listing1.setFloor(5);
        listing1.setNumberOfRooms(2);
        listing1.setStatus(ListingStatusType.ACTIVE);

        Listing listing2 = new Listing();
        listing2.setSellerId(2L);
        listing2.setBuildingId(2L);
        listing2.setTitle("3-к квартира, 85 м², 12/25 эт.");
        listing2.setDescription("Панорамный вид, новый дом");
        listing2.setPrice(new BigDecimal("25000000.00"));
        listing2.setIsPrimaryMarket(true);
        listing2.setIsRent(false);
        listing2.setTotalArea(new BigDecimal("85.00"));
        listing2.setLivingArea(new BigDecimal("55.00"));
        listing2.setKitchenArea(new BigDecimal("15.00"));
        listing2.setAddressDetails("кв. 120");
        listing2.setRenovation(RenovationType.DESIGNER);
        listing2.setPropertyType(PropertyType.APARTMENT);
        listing2.setFloor(12);
        listing2.setNumberOfRooms(3);
        listing2.setStatus(ListingStatusType.DRAFT);

        save(listing1);
        save(listing2);
    }

    @Override
    public Listing save(Listing entity) {
        if (entity.getListingId() == null) {
            entity.setListingId(nextId++);
        } else if (entity.getListingId() >= nextId) {
            nextId = entity.getListingId() + 1;
        }
        listingsMap.put(entity.getListingId(), entity);
        return entity;
    }

    @Override
    public Optional<Listing> findById(Long id) {
        return Optional.ofNullable(listingsMap.get(id));
    }

    @Override
    public List<Listing> findAll() {
        return new ArrayList<>(listingsMap.values());
    }

    @Override
    public void deleteById(Long id) {
        listingsMap.remove(id);
    }
}