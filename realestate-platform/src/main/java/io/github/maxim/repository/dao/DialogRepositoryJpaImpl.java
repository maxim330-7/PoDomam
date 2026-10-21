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
    public List<Dialog> findAll() {
        return super.findAll();
    }

    @Override
    public List<Dialog> findAccessibleByEmail(String email) {
        return entityManager.createQuery("SELECT DISTINCT d FROM Dialog d "
                        + "LEFT JOIN d.listing l "
                        + "WHERE d.buyer.email = :email OR l.seller.email = :email "
                        + "OR (l IS NULL AND d.assignedAdmin.email = :email)", Dialog.class)
                .setParameter("email", email)
                .getResultList();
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
