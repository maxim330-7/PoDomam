package io.github.maxim.repository.dao;

import java.util.ArrayList;
import java.util.UUID;

import io.github.maxim.dto.ListingFilterDto;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.User;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.entity.Listing;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import io.github.maxim.enums.ListingStatusType;

import java.util.List;
import java.util.Optional;

@Repository
public class ListingRepositoryJpaImpl extends AbstractDao<Listing, UUID> implements ListingRepository {

    public ListingRepositoryJpaImpl() { super(Listing.class); }

    @Override
    public List<Listing> search(ListingFilterDto filter, boolean onlyPublic, int offset, int size) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Listing> cq = cb.createQuery(Listing.class);
        Root<Listing> root = cq.from(Listing.class);

        cq.distinct(true);

        Join<Listing, Building> buildingJoin = root.join("building", JoinType.LEFT);
        Join<Listing, User> sellerJoin = root.join("seller", JoinType.LEFT);

        List<Predicate> predicates = buildPredicates(cb, root, buildingJoin, sellerJoin, filter, onlyPublic);
        cq.select(root).where(predicates.toArray(new Predicate[0]));

        applySorting(cb, cq, root, filter.getSortBy());

        return entityManager.createQuery(cq)
                .setFirstResult(offset)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public long countSearch(ListingFilterDto filter, boolean onlyPublic) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Listing> root = cq.from(Listing.class);

        Join<Listing, Building> buildingJoin = root.join("building", JoinType.LEFT);
        Join<Listing, User> sellerJoin = root.join("seller", JoinType.LEFT);

        List<Predicate> predicates = buildPredicates(cb, root, buildingJoin, sellerJoin, filter, onlyPublic);
        cq.select(cb.count(root)).where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(cq).getSingleResult();
    }

    private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<Listing> root,
                                            Join<Listing, Building> building,
                                            Join<Listing, User> seller,
                                            ListingFilterDto filter, boolean onlyPublic) {
        List<Predicate> predicates = new ArrayList<>();

        //Цена
        if (filter.getMinPrice() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
        }
        if (filter.getMaxPrice() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
        }

        //Тип объекта
        if (filter.getPropertyType() != null) {
            predicates.add(cb.equal(root.get("propertyType"), filter.getPropertyType()));
        }

        //Количество комнат
        if (filter.getNumberOfRooms() != null && !filter.getNumberOfRooms().isEmpty()) {
            predicates.add(root.get("numberOfRooms").in(filter.getNumberOfRooms()));
        }

        //Ремонт
        if (filter.getRenovation() != null) {
            predicates.add(cb.equal(root.get("renovation"), filter.getRenovation()));
        }

        //Площади
        if (filter.getMinTotalArea() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("totalArea"), filter.getMinTotalArea()));
        }
        if (filter.getMaxTotalArea() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("totalArea"), filter.getMaxTotalArea()));
        }
        if (filter.getMinLivingArea() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("livingArea"), filter.getMinLivingArea()));
        }
        if (filter.getMaxLivingArea() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("livingArea"), filter.getMaxLivingArea()));
        }
        if (filter.getMinKitchenArea() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("kitchenArea"), filter.getMinKitchenArea()));
        }
        if (filter.getMaxKitchenArea() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("kitchenArea"), filter.getMaxKitchenArea()));
        }

        //Фильтры по зданию
        if (filter.getParking() != null) {
            predicates.add(cb.equal(building.get("parking"), filter.getParking()));
        }
        if (filter.getElevator() != null) {
            predicates.add(cb.equal(building.get("elevator"), filter.getElevator()));
        }
        if (filter.getWallMaterial() != null) {
            predicates.add(cb.equal(building.get("wallMaterial"), filter.getWallMaterial()));
        }

        //Публичность (только активные объявления продавцов без блокировки)
        if (onlyPublic) {
            predicates.add(cb.equal(root.get("status"), ListingStatusType.ACTIVE));
            predicates.add(cb.isNull(root.get("deletedAt")));
            predicates.add(cb.isFalse(seller.get("isBlocked")));
            predicates.add(cb.isNull(seller.get("deletedAt")));
        }

        return predicates;
    }

    private void applySorting(CriteriaBuilder cb, CriteriaQuery<?> cq, Root<Listing> root, String sortBy) {
        if (sortBy == null) {
            sortBy = "createdAt_desc";
        }
        switch (sortBy) {
            case "price_asc" -> cq.orderBy(cb.asc(root.get("price")), cb.asc(root.get("listingId")));
            case "price_desc" -> cq.orderBy(cb.desc(root.get("price")), cb.desc(root.get("listingId")));
            case "area_asc" -> cq.orderBy(cb.asc(root.get("totalArea")), cb.asc(root.get("listingId")));
            case "area_desc" -> cq.orderBy(cb.desc(root.get("totalArea")), cb.desc(root.get("listingId")));
            default -> cq.orderBy(cb.desc(root.get("createdAt")), cb.desc(root.get("listingId")));
        }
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

    // ListingRepositoryJpaImpl.java
    @Override
    public boolean existsByBuildingIdAndPropertyType(UUID buildingId, PropertyType propertyType) {
        Long count = entityManager.createQuery("""
            SELECT COUNT(l)
              FROM Listing l
             WHERE l.building.buildingId = :buildingId
               AND l.propertyType = :propertyType
               AND l.deletedAt IS NULL
            """, Long.class)
                .setParameter("buildingId", buildingId)
                .setParameter("propertyType", propertyType)
                .getSingleResult();
        return count > 0;
    }

}
