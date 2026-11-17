package io.github.maxim.repository.dao;

import io.github.maxim.dto.BuildingFilterDto;
import io.github.maxim.entity.Building;
import io.github.maxim.repository.BuildingRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BuildingDaoJpaImpl extends AbstractDao<Building, UUID> implements BuildingRepository {
    public BuildingDaoJpaImpl() { super(Building.class); }

    @Override
    public List<Building> search(BuildingFilterDto filter, int offset, int size) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Building> query = cb.createQuery(Building.class);
        Root<Building> root = query.from(Building.class);

        query.select(root).where(buildPredicates(cb, root, filter).toArray(new Predicate[0]));
        applySorting(cb, query, root, filter.getSortBy());
        return entityManager.createQuery(query).setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countSearch(BuildingFilterDto filter) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<Building> root = query.from(Building.class);
        query.select(cb.count(root)).where(buildPredicates(cb, root, filter).toArray(new Predicate[0]));
        return entityManager.createQuery(query).getSingleResult();
    }

    @Override
    public Optional<Building> findByAddress(String country, String region, String locality,
                                            String street, String houseNumber) {
        return entityManager.createQuery("""
                        SELECT b FROM Building b
                         WHERE LOWER(TRIM(b.country)) = LOWER(TRIM(:country))
                           AND LOWER(TRIM(b.region)) = LOWER(TRIM(:region))
                           AND LOWER(TRIM(b.locality)) = LOWER(TRIM(:locality))
                           AND LOWER(TRIM(b.street)) = LOWER(TRIM(:street))
                           AND LOWER(TRIM(b.houseNumber)) = LOWER(TRIM(:houseNumber))
                        """, Building.class)
                .setParameter("country", country)
                .setParameter("region", region)
                .setParameter("locality", locality)
                .setParameter("street", street)
                .setParameter("houseNumber", houseNumber)
                .getResultStream().findFirst();
    }

    private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<Building> root, BuildingFilterDto filter) {
        List<Predicate> predicates = new ArrayList<>();
        addContainsPredicate(cb, root, predicates, "country", filter.getCountry());
        addContainsPredicate(cb, root, predicates, "region", filter.getRegion());
        addContainsPredicate(cb, root, predicates, "locality", filter.getLocality());
        addContainsPredicate(cb, root, predicates, "street", filter.getStreet());
        addContainsPredicate(cb, root, predicates, "houseNumber", filter.getHouseNumber());
        if (filter.getWallMaterial() != null) predicates.add(cb.equal(root.get("wallMaterial"), filter.getWallMaterial()));
        if (filter.getElevator() != null) predicates.add(cb.equal(root.get("elevator"), filter.getElevator()));
        if (filter.getParking() != null) predicates.add(cb.equal(root.get("parking"), filter.getParking()));
        if (filter.getMinFloorsTotal() != null) predicates.add(cb.greaterThanOrEqualTo(root.get("floorsTotal"), filter.getMinFloorsTotal()));
        if (filter.getMaxFloorsTotal() != null) predicates.add(cb.lessThanOrEqualTo(root.get("floorsTotal"), filter.getMaxFloorsTotal()));
        if (filter.getMinYearBuilt() != null) predicates.add(cb.greaterThanOrEqualTo(root.get("yearBuilt"), filter.getMinYearBuilt()));
        if (filter.getMaxYearBuilt() != null) predicates.add(cb.lessThanOrEqualTo(root.get("yearBuilt"), filter.getMaxYearBuilt()));
        return predicates;
    }

    private void addContainsPredicate(CriteriaBuilder cb, Root<Building> root, List<Predicate> predicates,
                                     String field, String value) {
        if (value != null && !value.isBlank()) {
            predicates.add(cb.like(cb.lower(root.get(field)), "%" + value.trim().toLowerCase(java.util.Locale.ROOT) + "%"));
        }
    }

    private void applySorting(CriteriaBuilder cb, CriteriaQuery<?> query, Root<Building> root, String sortBy) {
        if (sortBy == null) sortBy = "createdAt_desc";
        switch (sortBy) {
            case "year_asc" -> query.orderBy(cb.asc(root.get("yearBuilt")), cb.asc(root.get("buildingId")));
            case "year_desc" -> query.orderBy(cb.desc(root.get("yearBuilt")), cb.desc(root.get("buildingId")));
            case "floors_asc" -> query.orderBy(cb.asc(root.get("floorsTotal")), cb.asc(root.get("buildingId")));
            case "floors_desc" -> query.orderBy(cb.desc(root.get("floorsTotal")), cb.desc(root.get("buildingId")));
            default -> query.orderBy(cb.desc(root.get("createdAt")), cb.desc(root.get("buildingId")));
        }
    }
}
