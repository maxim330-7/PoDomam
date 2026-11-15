package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.repository.DialogRepository;
import io.github.maxim.entity.Dialog;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class DialogRepositoryJpaImpl extends AbstractDao<Dialog, UUID> implements DialogRepository {

    public DialogRepositoryJpaImpl() { super(Dialog.class); }

    @Override
    public List<Dialog> findAccessibleByUserId(UUID id, int offset, int size) {
        return entityManager.createQuery("""
                    SELECT d FROM Dialog d
                     LEFT JOIN d.listing l
                     LEFT JOIN l.seller seller
                     WHERE (d.buyer.userId = :userId OR d.assignedAdmin.userId = :userId OR seller.userId = :userId)
                       AND (l IS NULL OR l.deletedAt IS NULL)
                     ORDER BY d.createdAt DESC, d.dialogId DESC
                    """, Dialog.class)
                .setParameter("userId", id).setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countAccessibleByUserId(UUID id) {
        return entityManager.createQuery("SELECT COUNT(d) FROM Dialog d LEFT JOIN d.listing l LEFT JOIN l.seller seller WHERE (d.buyer.userId = :userId OR d.assignedAdmin.userId = :userId OR seller.userId = :userId) AND (l IS NULL OR l.deletedAt IS NULL)", Long.class)
                .setParameter("userId", id).getSingleResult();
    }

    @Override
    public List<Dialog> findAllSupportDialogs(int offset, int size) {
        return entityManager.createQuery("SELECT d FROM Dialog d WHERE d.listing IS NULL ORDER BY d.createdAt DESC, d.dialogId DESC", Dialog.class)
                .setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countAllSupportDialogs() {
        return entityManager.createQuery("SELECT COUNT(d) FROM Dialog d WHERE d.listing IS NULL", Long.class).getSingleResult();
    }

    @Override
    public long countByListingId(UUID listingId) {
        return entityManager.createQuery("""
                        SELECT COUNT(d) FROM Dialog d
                         WHERE d.listing.listingId = :listingId
                        """, Long.class)
                .setParameter("listingId", listingId)
                .getSingleResult();
    }

    @Override
    public Optional<Dialog> findByListingIdAndBuyerId(UUID listingId, UUID buyerId) {
        return entityManager
                .createQuery("SELECT d FROM Dialog d WHERE d.listing.listingId = :listingId AND d.buyer.userId = :buyerId AND d.listing.deletedAt IS NULL",
                        Dialog.class)
                .setParameter("listingId", listingId)
                .setParameter("buyerId", buyerId)
                .getResultList().stream().findFirst();
    }

    @Override
    public Optional<Dialog> findSupportDialogByBuyerId(UUID buyerId) {
        return entityManager.createQuery("SELECT d FROM Dialog d "
                        + "WHERE d.listing IS NULL AND d.buyer.userId = :buyerId", Dialog.class)
                .setParameter("buyerId", buyerId)
                .getResultList().stream().findFirst();
    }

}
