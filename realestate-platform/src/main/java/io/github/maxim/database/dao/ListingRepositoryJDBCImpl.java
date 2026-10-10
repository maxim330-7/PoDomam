package io.github.maxim.database.dao;

import io.github.maxim.ConnectionHolder;
import io.github.maxim.database.ListingRepository;
import io.github.maxim.entity.Listing;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import org.springframework.stereotype.Repository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Repository
public class ListingRepositoryJDBCImpl implements ListingRepository {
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

    public ListingRepositoryJDBCImpl(ConnectionHolder connectionHolder) {
        this.connectionHolder = connectionHolder;
    }

    @Override
    public Listing save(Listing entity) {
        return entity.getListingId() == null ? insert(entity) : update(entity);
    }

    private Listing insert(Listing entity) {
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

    private Listing update(Listing entity) {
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

    private void bindAllFields(PreparedStatement ps, Listing entity) throws SQLException {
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
    public Optional<Listing> findById(Long id) {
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
    public List<Listing> findAll() {
        List<Listing> listings = new ArrayList<>();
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

    private Listing mapRow(ResultSet rs) throws SQLException {
        Listing listing = new Listing();
        listing.setListingId(rs.getLong("listing_id"));
        listing.setSellerId(rs.getLong("seller_id"));
        listing.setBuildingId(rs.getLong("building_id"));
        listing.setTitle(rs.getString("title"));
        listing.setDescription(rs.getString("description"));
        listing.setPrice(rs.getBigDecimal("price"));
        listing.setIsPrimaryMarket(rs.getBoolean("is_primary_market"));
        listing.setIsRent(rs.getBoolean("is_rent"));
        listing.setTotalArea(rs.getBigDecimal("total_area"));
        listing.setLivingArea(rs.getBigDecimal("living_area"));
        listing.setKitchenArea(rs.getBigDecimal("kitchen_area"));
        listing.setAddressDetails(rs.getString("address_details"));
        listing.setRenovation(RenovationType.valueOf(rs.getString("renovation")));
        listing.setPropertyType(PropertyType.fromId(rs.getLong("property_type_id")));
        listing.setFloor((Integer) rs.getObject("floor"));
        listing.setNumberOfRooms((Integer) rs.getObject("number_of_rooms"));
        listing.setStatus(ListingStatusType.fromId(rs.getLong("status_id")));

        Timestamp createdAt = rs.getTimestamp("created_at");
        listing.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);

        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        listing.setDeletedAt(deletedAt != null ? deletedAt.toLocalDateTime() : null);

        listing.setDeletedBy((Long) rs.getObject("deleted_by"));
        return listing;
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