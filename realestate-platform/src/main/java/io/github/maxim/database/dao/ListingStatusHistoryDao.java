package io.github.maxim.database.dao;

import io.github.maxim.ConnectionHolder;
import io.github.maxim.database.ListingStatusHistoryDatabase;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.enums.ListingStatusType;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Component
public class ListingStatusHistoryDao implements ListingStatusHistoryDatabase {

    private final ConnectionHolder connectionHolder;

    private static final String INSERT = """
            INSERT INTO listing_status_history (
                updated_by, listing_id, old_status_id, new_status_id, updated_at, description
            ) VALUES (?, ?, ?, ?, ?, ?)
            RETURNING log_id
            """;

    private static final String UPDATE = """
            UPDATE listing_status_history SET
                updated_by = ?, listing_id = ?, old_status_id = ?, new_status_id = ?,
                updated_at = ?, description = ?
            WHERE log_id = ?
            """;

    private static final String SELECT_BY_ID =
            "SELECT * FROM listing_status_history WHERE log_id = ?";
    private static final String SELECT_ALL =
            "SELECT * FROM listing_status_history";
    private static final String DELETE =
            "DELETE FROM listing_status_history WHERE log_id = ?";

    public ListingStatusHistoryDao(ConnectionHolder connectionHolder) {
        this.connectionHolder = connectionHolder;
    }

    @Override
    public ListingStatusHistory save(ListingStatusHistory entity) {
        return entity.getLogId() == null ? insert(entity) : update(entity);
    }

    private ListingStatusHistory insert(ListingStatusHistory entity) {
        Connection connection = connectionHolder.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(INSERT)) {
            bindAllFields(ps, entity);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    entity.setLogId(rs.getLong("log_id"));
                }
            }
            return entity;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert listing status history", e);
        }
    }

    private ListingStatusHistory update(ListingStatusHistory entity) {
        Connection connection = connectionHolder.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(UPDATE)) {
            bindAllFields(ps, entity);
            ps.setLong(7, entity.getLogId());

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new NoSuchElementException(
                        "Listing status history not found: id=" + entity.getLogId());
            }
            return entity;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update listing status history", e);
        }
    }

    private void bindAllFields(PreparedStatement ps, ListingStatusHistory entity) throws SQLException {
        ps.setLong(1, entity.getUpdatedBy());
        ps.setLong(2, entity.getListingId());
        ps.setLong(3, entity.getOldStatus().getId());
        ps.setLong(4, entity.getNewStatus().getId());
        ps.setTimestamp(5, entity.getUpdatedAt() != null
                ? Timestamp.valueOf(entity.getUpdatedAt())
                : new Timestamp(System.currentTimeMillis()));
        ps.setString(6, entity.getDescription());
    }

    @Override
    public Optional<ListingStatusHistory> findById(Long id) {
        Connection connection = connectionHolder.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find listing status history by id=" + id, e);
        }
    }

    @Override
    public List<ListingStatusHistory> findAll() {
        List<ListingStatusHistory> result = new ArrayList<>();
        Connection connection = connectionHolder.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all listing status history", e);
        }
        return result;
    }

    private ListingStatusHistory mapRow(ResultSet rs) throws SQLException {
        return ListingStatusHistory.builder()
                .logId(rs.getLong("log_id"))
                .updatedBy(rs.getLong("updated_by"))
                .listingId(rs.getLong("listing_id"))
                .oldStatus(ListingStatusType.fromId(rs.getLong("old_status_id")))
                .newStatus(ListingStatusType.fromId(rs.getLong("new_status_id")))
                .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
                .description(rs.getString("description"))
                .build();
    }

    @Override
    public void deleteById(Long id) {
        Connection connection = connectionHolder.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete listing status history id=" + id, e);
        }
    }
}