package io.github.maxim.repository.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.entity.Listing;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import io.github.maxim.entity.Listing_;
import io.github.maxim.enums.ListingStatusType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class ListingRepositoryJpaImpl extends AbstractDao<Listing, Long>  implements ListingRepository {

    public ListingRepositoryJpaImpl() {
        super(Listing.class);
    }

    @Override
    public Listing save(Listing entity) {
        if (entity.getListingId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public void deleteById(Long id) {
        super.delete(id);
    }

    @Override
    public Optional<Listing> findById(Long id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<Listing> findAll() {
        return super.findAll();
    }

    @Override
    public List<Listing> findBySellerId(Long sellerId) {
        return entityManager.createQuery(
                        "SELECT l FROM Listing l WHERE l.seller.userId = :sellerId ORDER BY l.createdAt DESC",
                        Listing.class)
                .setParameter("sellerId", sellerId)
                .getResultList();
    }

    @Override
    public int hideActiveBySeller(Long sellerId) {
        return entityManager.createQuery(
                        "UPDATE Listing l SET l.status = :hidden WHERE l.seller.userId = :sellerId AND l.status = :active")
                .setParameter("hidden", ListingStatusType.HIDDEN)
                .setParameter("active", ListingStatusType.ACTIVE)
                .setParameter("sellerId", sellerId)
                .executeUpdate();
    }

    @Override
    public List<Listing> findPublicListings() {
        return entityManager.createQuery("""
                        SELECT l FROM Listing l
                         WHERE l.status = :active
                           AND l.deletedAt IS NULL
                           AND l.seller.isBlocked = false
                           AND l.seller.deletedAt IS NULL
                         ORDER BY l.createdAt DESC
                        """, Listing.class)
                .setParameter("active", ListingStatusType.ACTIVE)
                .getResultList();
    }

    @Override
    public List<Listing> findByPriceBetween(
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Listing> cq = cb.createQuery(Listing.class);
        Root<Listing> root = cq.from(Listing.class);

        cq.select(root)
                .where(
                        cb.between(
                                root.get(Listing_.price),
                                minPrice,
                                maxPrice
                        )
                );

        return entityManager.createQuery(cq).getResultList();
    }

    @Override
    public List<Listing> findPublicByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return entityManager.createQuery("""
                        SELECT l FROM Listing l
                         WHERE l.price BETWEEN :minPrice AND :maxPrice
                           AND l.status = :active
                           AND l.deletedAt IS NULL
                           AND l.seller.isBlocked = false
                           AND l.seller.deletedAt IS NULL
                         ORDER BY l.createdAt DESC
                        """, Listing.class)
                .setParameter("minPrice", minPrice)
                .setParameter("maxPrice", maxPrice)
                .setParameter("active", ListingStatusType.ACTIVE)
                .getResultList();
    }

    @Override
    public Optional<Listing> findByIdWithBuilding(Long id) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Listing> cq = cb.createQuery(Listing.class);
        Root<Listing> root = cq.from(Listing.class);

        root.fetch(Listing_.building, JoinType.INNER);
        cq.select(root).where(cb.equal(root.get(Listing_.listingId), id));

        List<Listing> result = entityManager.createQuery(cq).getResultList();
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    @Override
    public Optional<Listing> findByIdWithBuildingJpql(Long id) {
        List<Listing> list = entityManager.createQuery("""
                        SELECT l
                        FROM Listing l
                        JOIN FETCH l.building
                        WHERE l.listingId = :id
                        """,
                Listing.class)
                .setParameter("id", id)
                .getResultList();
        return list.stream().findFirst();
    }

    @Override
    public Optional<Listing> findByIdWithBuildingGraph(Long id) {
        var graph = entityManager.createEntityGraph(Listing.class);
        graph.addAttributeNodes("building");

        List<Listing> list = entityManager.createQuery("SELECT l FROM Listing l WHERE l.listingId = :id",
                        Listing.class)
                .setParameter("id", id)
                .setHint("jakarta.persistence.fetchgraph", graph)
                .getResultList();
        return list.stream().findFirst();
    }
}
