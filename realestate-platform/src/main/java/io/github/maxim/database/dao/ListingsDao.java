package io.github.maxim.database.dao;

import io.github.maxim.ConnectionHolder;
import io.github.maxim.database.ListingsDatabase;
import io.github.maxim.entity.Listings;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
public class ListingsDao implements ListingsDatabase {

    private final Map<Long, Listings> listingsMap = new HashMap<>();
    private long nextId = 1L;
    private final ConnectionHolder connectionHolder;

    public ListingsDao(ConnectionHolder connectionHolder) {
        this.connectionHolder = connectionHolder;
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
        List<Listings> listings = new ArrayList<>();

        String query = "SELECT * from listings";
        try(Connection connection = connectionHolder.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()){
                Listings listing = Listings.builder()
                        .listingId(resultSet.getLong("listing_id"))
                        .sellerId(resultSet.getLong("seller_id"))
                        .buildingId(resultSet.getLong("building_id"))
                        .title(resultSet.getString("title"))
                        .description(resultSet.getString("description"))
                        .price(resultSet.getBigDecimal("price"))
                        .isPrimaryMarket(resultSet.getBoolean("is_primary_market"))
                        .isRent(resultSet.getBoolean("is_rent"))
                        .totalArea(resultSet.getBigDecimal("total_area"))
                        .livingArea(resultSet.getBigDecimal("living_area"))
                        .kitchenArea(resultSet.getBigDecimal("kitchen_area"))
                        .addressDetails(resultSet.getString("address_details"))
                        .renovation(RenovationType.valueOf(resultSet.getString("renovation")))
                        .propertyType(PropertyType.fromId(resultSet.getLong("property_type_id")))
                        .floor((Integer) resultSet.getObject("floor"))
                        .numberOfRooms((Integer) resultSet.getObject("number_of_rooms"))
                        .status(ListingStatusType.fromId(resultSet.getLong("status_id")))
                        .createdAt(resultSet.getTimestamp("created_at").toLocalDateTime())
                        .deletedAt(resultSet.getTimestamp("deleted_at") != null
                                ? resultSet.getTimestamp("deleted_at").toLocalDateTime()
                                : null)
                        .deletedBy((Long) resultSet.getObject("deleted_by"))
                        .build();

                listings.add(listing);

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return listings;
    }

    @Override
    public void deleteById(Long id) {
        listingsMap.remove(id);
    }
}