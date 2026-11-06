package io.github.maxim.repository.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.entity.Dialog;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class DialogRepositoryJpaImpl extends AbstractDao<Dialog, Long> implements DialogRepository {

    public DialogRepositoryJpaImpl() {
        super(Dialog.class);
    }

    @Override
    public Dialog save(Dialog entity) {
        if (entity.getDialogId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public Optional<Dialog> findById(Long id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<Dialog> findAccessibleByUserId(Long id) {
        return entityManager.createQuery("""
                    SELECT d FROM Dialog d
                     WHERE d.buyer.userId = :userId
                        OR d.assignedAdmin.userId = :userId
                        OR d.listing.seller.userId = :userId
                     ORDER BY d.createdAt DESC
                    """, Dialog.class)
                .setParameter("userId", id)
                .getResultList();
    }

    @Override
    public List<Dialog> findAllSupportDialogs() {
        return entityManager.createQuery("""
            SELECT d FROM Dialog d
             WHERE d.listing IS NULL
             ORDER BY d.createdAt DESC
            """, Dialog.class)
                .getResultList();
    }

    @Override
    public long countByListingId(Long listingId) {
        return entityManager.createQuery("""
                        SELECT COUNT(d) FROM Dialog d
                         WHERE d.listing.listingId = :listingId
                        """, Long.class)
                .setParameter("listingId", listingId)
                .getSingleResult();
    }

    @Override
    public Optional<Dialog> findByListingIdAndBuyerId(Long listingId, Long buyerId) {
        return entityManager
                .createQuery("SELECT d FROM Dialog d WHERE d.listing.listingId = :listingId AND d.buyer.userId = :buyerId",
                        Dialog.class)
                .setParameter("listingId", listingId)
                .setParameter("buyerId", buyerId)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Optional<Dialog> findSupportDialogByBuyerId(Long buyerId) {
        return entityManager.createQuery("SELECT d FROM Dialog d "
                        + "WHERE d.listing IS NULL AND d.buyer.userId = :buyerId", Dialog.class)
                .setParameter("buyerId", buyerId)
                .getResultStream()
                .findFirst();
    }

    @Override
    public void deleteById(Long id) {
        super.delete(id);
    }
}
