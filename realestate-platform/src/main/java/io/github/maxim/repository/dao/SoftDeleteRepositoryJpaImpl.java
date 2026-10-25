package io.github.maxim.repository.dao;

import io.github.maxim.repository.SoftDeleteRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class SoftDeleteRepositoryJpaImpl implements SoftDeleteRepository {

    @PersistenceContext
    private EntityManager em;

    //мягкое удаление

    @Override
    public int softDeleteUser(Long userId, LocalDateTime at) {
        return em.createNativeQuery(
                        "UPDATE users SET deleted_at = :at WHERE user_id = :id AND deleted_at IS NULL")
                .setParameter("at", at).setParameter("id", userId).executeUpdate();
    }

    @Override
    public int softDeleteListingsBySeller(Long sellerId, LocalDateTime at) {
        return em.createNativeQuery(
                        "UPDATE listings SET deleted_at = :at WHERE seller_id = :id AND deleted_at IS NULL")
                .setParameter("at", at).setParameter("id", sellerId).executeUpdate();
    }

    @Override
    public int softDeleteListing(Long listingId, LocalDateTime at) {
        return em.createNativeQuery(
                        "UPDATE listings SET deleted_at = :at WHERE listing_id = :id AND deleted_at IS NULL")
                .setParameter("at", at).setParameter("id", listingId).executeUpdate();
    }

    //чтение удалённых

    @Override
    public Optional<LocalDateTime> findUserDeletedAt(Long userId) {
        List<?> rows = em.createNativeQuery(
                        "SELECT deleted_at FROM users WHERE user_id = :id AND deleted_at IS NOT NULL")
                .setParameter("id", userId).getResultList();
        return rows.isEmpty() ? Optional.empty() : Optional.of(toLocalDateTime(rows.get(0)));
    }

    @Override
    public Optional<DeletedListing> findDeletedListing(Long listingId) {
        List<?> rows = em.createNativeQuery(
                        "SELECT seller_id, deleted_at FROM listings WHERE listing_id = :id AND deleted_at IS NOT NULL")
                .setParameter("id", listingId).getResultList();
        if (rows.isEmpty()) return Optional.empty();
        Object[] r = (Object[]) rows.get(0);
        return Optional.of(new DeletedListing(((Number) r[0]).longValue(), toLocalDateTime(r[1])));
    }

    //восстановление

    @Override
    public int restoreUser(Long userId, LocalDateTime deletedAt) {
        return em.createNativeQuery(
                        "UPDATE users SET deleted_at = NULL WHERE user_id = :id AND deleted_at = :ts")
                .setParameter("id", userId).setParameter("ts", deletedAt).executeUpdate();
    }

    /** Возвращает только те объявления, что были удалены вместе с пользователем (тот же timestamp). */
    @Override
    public int restoreListingsBySeller(Long sellerId, LocalDateTime deletedAt) {
        return em.createNativeQuery(
                        "UPDATE listings SET deleted_at = NULL WHERE seller_id = :id AND deleted_at = :ts")
                .setParameter("id", sellerId).setParameter("ts", deletedAt).executeUpdate();
    }

    /** Не восстанавливает объявление, если его продавец сам удалён. */
    @Override
    public int restoreListing(Long listingId) {
        return em.createNativeQuery("""
                        UPDATE listings SET deleted_at = NULL
                         WHERE listing_id = :id AND deleted_at IS NOT NULL
                           AND seller_id IN (SELECT user_id FROM users WHERE deleted_at IS NULL)
                        """)
                .setParameter("id", listingId).executeUpdate();
    }

    //окончательное удаление

    @Override
    public int purgeUsersDeletedBefore(LocalDateTime cutoff) {
        String expired = "SELECT user_id FROM users WHERE deleted_at < :cutoff";
        // диалоги по объявлениям этих пользователей (иначе listing_id станет NULL и диалог превратится в "поддержку")
        exec("DELETE FROM dialogs WHERE listing_id IN "
                + "(SELECT listing_id FROM listings WHERE seller_id IN (" + expired + "))", cutoff);
        exec("DELETE FROM listings WHERE seller_id IN (" + expired + ")", cutoff);
        // messages.sender_id без ON DELETE: убираем сообщения, иначе FK не даст удалить пользователя
        exec("DELETE FROM messages WHERE sender_id IN (" + expired + ")", cutoff);
        return exec("DELETE FROM users WHERE deleted_at < :cutoff", cutoff);
    }

    @Override
    public int purgeListingsDeletedBefore(LocalDateTime cutoff) {
        exec("DELETE FROM dialogs WHERE listing_id IN "
                + "(SELECT listing_id FROM listings WHERE deleted_at < :cutoff)", cutoff);
        return exec("DELETE FROM listings WHERE deleted_at < :cutoff", cutoff);
    }

    private int exec(String sql, LocalDateTime cutoff) {
        return em.createNativeQuery(sql).setParameter("cutoff", cutoff).executeUpdate();
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value instanceof LocalDateTime ldt) return ldt;
        if (value instanceof Timestamp ts) return ts.toLocalDateTime();
        throw new IllegalStateException("Unexpected timestamp type: " + value.getClass());
    }
}