package io.github.maxim.repository.dao;

import java.util.ArrayList;
import java.util.UUID;

import io.github.maxim.repository.ListingRepository;
import io.github.maxim.entity.Listing;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import io.github.maxim.enums.ListingStatusType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class ListingRepositoryJpaImpl extends AbstractDao<Listing, UUID> implements ListingRepository {

    public ListingRepositoryJpaImpl() { super(Listing.class); }

    @Override
    public List<Listing> search(BigDecimal minPrice, BigDecimal maxPrice, boolean onlyPublic, int offset, int size) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Listing> cq = cb.createQuery(Listing.class);
        Root<Listing> root = cq.from(Listing.class);

        cq.select(root).where(buildPredicates(cb, root, minPrice, maxPrice, onlyPublic));
        cq.orderBy(cb.desc(root.get("createdAt")), cb.desc(root.get("listingId")));

        return entityManager.createQuery(cq)
                .setFirstResult(offset)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public long countSearch(BigDecimal minPrice, BigDecimal maxPrice, boolean onlyPublic) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Listing> root = cq.from(Listing.class);

        cq.select(cb.count(root)).where(buildPredicates(cb, root, minPrice, maxPrice, onlyPublic));

        return entityManager.createQuery(cq).getSingleResult();
    }

    /**
     * Собирает WHERE из опциональных фильтров.
     */
    private Predicate[] buildPredicates(CriteriaBuilder cb, Root<Listing> root,
                                        BigDecimal minPrice, BigDecimal maxPrice, boolean onlyPublic) {
        List<Predicate> predicates = new ArrayList<>();

        if (minPrice != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }
        if (maxPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }
        if (onlyPublic) {
            predicates.add(cb.equal(root.get("status"), ListingStatusType.ACTIVE));
            predicates.add(cb.isNull(root.get("deletedAt")));
            predicates.add(cb.isFalse(root.get("seller").get("isBlocked")));
            predicates.add(cb.isNull(root.get("seller").get("deletedAt")));
        }

        return predicates.toArray(new Predicate[0]);
    }

    @Override
    public List<Listing> findBySellerId(UUID sellerId, int offset, int size) {
        return entityManager.createQuery("SELECT l FROM Listing l WHERE l.seller.userId = :sellerId AND l.deletedAt IS NULL ORDER BY l.createdAt DESC, l.listingId DESC", Listing.class)
                .setParameter("sellerId", sellerId).setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countBySellerId(UUID sellerId) {
        return entityManager.createQuery("SELECT COUNT(l) FROM Listing l WHERE l.seller.userId = :sellerId AND l.deletedAt IS NULL", Long.class)
                .setParameter("sellerId", sellerId).getSingleResult();
    }

    @Override
    public int hideActiveBySeller(UUID sellerId) {
        return entityManager.createQuery(
                        "UPDATE Listing l SET l.status = :hidden WHERE l.seller.userId = :sellerId AND l.status = :active")
                .setParameter("hidden", ListingStatusType.HIDDEN)
                .setParameter("active", ListingStatusType.ACTIVE)
                .setParameter("sellerId", sellerId)
                .executeUpdate();
    }

    @Override
    public Optional<Listing> findByIdWithBuilding(UUID id) {
        List<Listing> result = entityManager.createQuery("SELECT l FROM Listing l JOIN FETCH l.building WHERE l.listingId = :id AND l.deletedAt IS NULL", Listing.class)
                .setParameter("id", id).getResultList();
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    @Override
    public List<Listing> findModerationQueue(int offset, int size) {
        return entityManager.createQuery("""
            SELECT l FROM Listing l
             WHERE l.status = :status
               AND l.deletedAt IS NULL
             ORDER BY (
                 SELECT MAX(h.updatedAt)
                   FROM ListingStatusHistory h
                  WHERE h.listing = l
                    AND h.newStatus = :status
             ) ASC, l.listingId ASC
            """, Listing.class)
                .setParameter("status", ListingStatusType.MODERATION)
                .setFirstResult(offset)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public long countModerationQueue() {
        return entityManager.createQuery("""
            SELECT COUNT(l) FROM Listing l
             WHERE l.status = :status
               AND l.deletedAt IS NULL
            """, Long.class)
                .setParameter("status", ListingStatusType.MODERATION)
                .getSingleResult();
    }

}
