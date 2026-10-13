package io.github.maxim.database.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.database.ListingRepository;
import io.github.maxim.entity.Listing;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import io.github.maxim.entity.Listing_;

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
    public Optional<Listing> findById(Long id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<Listing> findAll() {
        return super.findAll();
    }

    @Override
    public void deleteById(Long id) {
        super.delete(id);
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
    public Optional<Listing> findByIdWithBuilding(Long id) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Listing> cq = cb.createQuery(Listing.class);
        Root<Listing> root = cq.from(Listing.class);

        root.fetch(Listing_.building, JoinType.INNER);

        cq.select(root)
                .where(cb.equal(root.get(Listing_.listingId), id));

        return entityManager.createQuery(cq)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Optional<Listing> findByIdWithBuildingJpql(Long id) {
        return entityManager.createQuery(
                        """
                        SELECT l
                        FROM Listing l
                        JOIN FETCH l.building
                        WHERE l.listingId = :id
                        """,
                        Listing.class
                )
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Optional<Listing> findByIdWithBuildingGraph(Long id) {
        var graph = entityManager.createEntityGraph(Listing.class);
        graph.addAttributeNodes("building");

        return entityManager.createQuery(
                        "SELECT l FROM Listing l WHERE l.listingId = :id",
                        Listing.class
                )
                .setParameter("id", id)
                .setHint("jakarta.persistence.fetchgraph", graph)
                .getResultStream()
                .findFirst();
    }
}