package io.github.maxim.repository.dao;

import java.util.UUID;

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
public class ListingRepositoryJpaImpl extends AbstractDao<Listing, UUID>  implements ListingRepository {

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
    public void deleteById(UUID id) {
        super.delete(id);
    }

    @Override
    public void softDeleteById(UUID id) {
        Listing listing = entityManager.find(Listing.class, id);
        if (listing != null) {
            // Persist the hidden status first; @SoftDelete then updates deleted_at on remove.
            entityManager.flush();
            entityManager.remove(listing);
        }
    }

    @Override
    public Optional<Listing> findById(UUID id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<Listing> findAll() {
        return super.findAll();
    }

    @Override
    public List<Listing> findAll(int offset, int size) {
        return entityManager.createQuery("SELECT l FROM Listing l ORDER BY l.createdAt DESC, l.listingId DESC", Listing.class)
                .setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countAll() {
        return entityManager.createQuery("SELECT COUNT(l) FROM Listing l", Long.class).getSingleResult();
    }

    @Override
    public List<Listing> findBySellerId(UUID sellerId) {
        return entityManager.createQuery(
                        "SELECT l FROM Listing l WHERE l.seller.userId = :sellerId ORDER BY l.createdAt DESC",
                        Listing.class)
                .setParameter("sellerId", sellerId)
                .getResultList();
    }

    @Override
    public List<Listing> findBySellerId(UUID sellerId, int offset, int size) {
        return entityManager.createQuery("SELECT l FROM Listing l WHERE l.seller.userId = :sellerId ORDER BY l.createdAt DESC, l.listingId DESC", Listing.class)
                .setParameter("sellerId", sellerId).setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countBySellerId(UUID sellerId) {
        return entityManager.createQuery("SELECT COUNT(l) FROM Listing l WHERE l.seller.userId = :sellerId", Long.class)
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
    public List<Listing> findPublicListings(int offset, int size) {
        return entityManager.createQuery("""
                        SELECT l FROM Listing l WHERE l.status = :active AND l.deletedAt IS NULL
                           AND l.seller.isBlocked = false AND l.seller.deletedAt IS NULL
                         ORDER BY l.createdAt DESC, l.listingId DESC
                        """, Listing.class)
                .setParameter("active", ListingStatusType.ACTIVE).setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countPublicListings() {
        return entityManager.createQuery("SELECT COUNT(l) FROM Listing l WHERE l.status = :active AND l.deletedAt IS NULL AND l.seller.isBlocked = false AND l.seller.deletedAt IS NULL", Long.class)
                .setParameter("active", ListingStatusType.ACTIVE).getSingleResult();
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
    public List<Listing> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, int offset, int size) {
        return entityManager.createQuery("SELECT l FROM Listing l WHERE (:min IS NULL OR l.price >= :min) AND (:max IS NULL OR l.price <= :max) ORDER BY l.createdAt DESC, l.listingId DESC", Listing.class)
                .setParameter("min", minPrice).setParameter("max", maxPrice)
                .setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return entityManager.createQuery("SELECT COUNT(l) FROM Listing l WHERE (:min IS NULL OR l.price >= :min) AND (:max IS NULL OR l.price <= :max)", Long.class)
                .setParameter("min", minPrice).setParameter("max", maxPrice).getSingleResult();
    }

    @Override
    public List<Listing> findPublicByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, int offset, int size) {
        return entityManager.createQuery("""
                        SELECT l FROM Listing l WHERE (:minPrice IS NULL OR l.price >= :minPrice)
                           AND (:maxPrice IS NULL OR l.price <= :maxPrice)
                           AND l.status = :active AND l.deletedAt IS NULL
                           AND l.seller.isBlocked = false AND l.seller.deletedAt IS NULL
                         ORDER BY l.createdAt DESC, l.listingId DESC
                        """, Listing.class)
                .setParameter("minPrice", minPrice).setParameter("maxPrice", maxPrice)
                .setParameter("active", ListingStatusType.ACTIVE)
                .setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countPublicByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return entityManager.createQuery("SELECT COUNT(l) FROM Listing l WHERE (:minPrice IS NULL OR l.price >= :minPrice) AND (:maxPrice IS NULL OR l.price <= :maxPrice) AND l.status = :active AND l.deletedAt IS NULL AND l.seller.isBlocked = false AND l.seller.deletedAt IS NULL", Long.class)
                .setParameter("minPrice", minPrice).setParameter("maxPrice", maxPrice)
                .setParameter("active", ListingStatusType.ACTIVE).getSingleResult();
    }

    @Override
    public Optional<Listing> findByIdWithBuilding(UUID id) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Listing> cq = cb.createQuery(Listing.class);
        Root<Listing> root = cq.from(Listing.class);

        root.fetch(Listing_.building, JoinType.INNER);
        cq.select(root).where(cb.equal(root.get(Listing_.listingId), id));

        List<Listing> result = entityManager.createQuery(cq).getResultList();
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    @Override
    public Optional<Listing> findByIdWithBuildingJpql(UUID id) {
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
    public Optional<Listing> findByIdWithBuildingGraph(UUID id) {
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
