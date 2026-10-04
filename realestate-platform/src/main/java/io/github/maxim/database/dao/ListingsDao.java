package io.github.maxim.database.dao;

import io.github.maxim.ConnectionHolder;
import io.github.maxim.database.ListingsDatabase;
import io.github.maxim.entity.Listings;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.*;

@Component
public class ListingsDao implements ListingsDatabase {
    private final ConnectionHolder connectionHolder;

    private static final String SELECT_ALL_LISTINGS = "SELECT * from listings";
    private static final String INSERT_LISTINGS = """
        INSERT INTO listings (
            seller_id, building_id, title, description, price,
            is_primary_market, is_rent, total_area, living_area, kitchen_area,
            address_details, renovation, property_type_id,
            floor, number_of_rooms, status_id,
            created_at, deleted_at, deleted_by
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                  CAST(? AS renovation_type), ?, ?, ?, ?, ?, ?, ?)
        RETURNING listing_id
        """;
    private static final String UPDATE_LISTING = """
        UPDATE listings SET
            seller_id = ?, building_id = ?, title = ?, description = ?, price = ?,
            is_primary_market = ?, is_rent = ?, total_area = ?, living_area = ?,
            kitchen_area = ?, address_details = ?,
            renovation = CAST(? AS renovation_type),
            property_type_id = ?, floor = ?, number_of_rooms = ?, status_id = ?,
            created_at = ?, deleted_at = ?, deleted_by = ?
        WHERE listing_id = ?
        """;
    private static final String SELECT_LISTING_BY_ID = "SELECT * FROM listings WHERE listing_id = ?";
    private static final String DELETE_LISTING = "DELETE FROM listings WHERE listing_id = ?";

    public ListingsDao(ConnectionHolder connectionHolder) {
        this.connectionHolder = connectionHolder;
    }

    @Override
    public Listings save(Listings entity) {
        return entity.getListingId() == null ? insert(entity) : update(entity);
    }

    private Listings insert(Listings entity) {
        Connection connection = connectionHolder.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(INSERT_LISTINGS)) {
            bindAllFields(ps, entity);

            try (ResultSet keys = ps.executeQuery()) {
                if (keys.next()) {
                    entity.setListingId(keys.getLong("listing_id"));
                }
            }
            return entity;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert listing", e);
        }
    }

    private Listings update(Listings entity) {
        Connection connection = connectionHolder.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(UPDATE_LISTING)) {
            bindAllFields(ps, entity);
            ps.setLong(20, entity.getListingId());

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new NoSuchElementException("Listing not found: id=" + entity.getListingId());
            }
            return entity;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update listing", e);
        }
    }

    private void bindAllFields(PreparedStatement ps, Listings entity) throws SQLException {
        ps.setLong(1, entity.getSellerId());
        ps.setLong(2, entity.getBuildingId());
        ps.setString(3, entity.getTitle());
        ps.setString(4, entity.getDescription());
        ps.setBigDecimal(5, entity.getPrice());
        ps.setBoolean(6, entity.getIsPrimaryMarket());
        ps.setBoolean(7, entity.getIsRent());
        ps.setBigDecimal(8, entity.getTotalArea());
        ps.setBigDecimal(9, entity.getLivingArea());
        ps.setBigDecimal(10, entity.getKitchenArea());
        ps.setString(11, entity.getAddressDetails());
        ps.setString(12, entity.getRenovation().name());
        ps.setLong(13, entity.getPropertyType().getId());
        ps.setObject(14, entity.getFloor());
        ps.setObject(15, entity.getNumberOfRooms());
        ps.setLong(16, entity.getStatus().getId());

        ps.setTimestamp(17, entity.getCreatedAt() != null
                ? Timestamp.valueOf(entity.getCreatedAt())
                : new Timestamp(System.currentTimeMillis()));

        if (entity.getDeletedAt() != null) {
            ps.setTimestamp(18, Timestamp.valueOf(entity.getDeletedAt()));
        } else {
            ps.setNull(18, Types.TIMESTAMP);
        }

        if (entity.getDeletedBy() != null) {
            ps.setLong(19, entity.getDeletedBy());
        } else {
            ps.setNull(19, Types.BIGINT);
        }
    }

    @Override
    public Optional<Listings> findById(Long id) {
        Connection connection = connectionHolder.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(SELECT_LISTING_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet resultSet = ps.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update listing", e);
        }
    }

    @Override
    public List<Listings> findAll() {
        List<Listings> listings = new ArrayList<>();
        Connection connection = connectionHolder.getConnection();
        try(PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ALL_LISTINGS);
            ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()){
                listings.add(mapRow(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return listings;
    }

    private Listings mapRow(ResultSet rs) throws SQLException {
        return Listings.builder()
                .listingId(rs.getLong("listing_id"))
                .sellerId(rs.getLong("seller_id"))
                .buildingId(rs.getLong("building_id"))
                .title(rs.getString("title"))
                .description(rs.getString("description"))
                .price(rs.getBigDecimal("price"))
                .isPrimaryMarket(rs.getBoolean("is_primary_market"))
                .isRent(rs.getBoolean("is_rent"))
                .totalArea(rs.getBigDecimal("total_area"))
                .livingArea(rs.getBigDecimal("living_area"))
                .kitchenArea(rs.getBigDecimal("kitchen_area"))
                .addressDetails(rs.getString("address_details"))
                .renovation(RenovationType.valueOf(rs.getString("renovation")))
                .propertyType(PropertyType.fromId(rs.getLong("property_type_id")))
                .floor((Integer) rs.getObject("floor"))
                .numberOfRooms((Integer) rs.getObject("number_of_rooms"))
                .status(ListingStatusType.fromId(rs.getLong("status_id")))
                .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                .deletedAt(rs.getTimestamp("deleted_at") != null
                        ? rs.getTimestamp("deleted_at").toLocalDateTime()
                        : null)
                .deletedBy((Long) rs.getObject("deleted_by"))
                .build();
    }

    @Override
    public void deleteById(Long id) {
        Connection connection = connectionHolder.getConnection();
        try(PreparedStatement ps = connection.prepareStatement(DELETE_LISTING)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}