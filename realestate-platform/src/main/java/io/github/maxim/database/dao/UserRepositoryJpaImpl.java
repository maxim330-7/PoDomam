package io.github.maxim.database.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.database.UserRepository;
import io.github.maxim.entity.User;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserRepositoryJpaImpl extends AbstractDao<User, Long> implements UserRepository {
    public UserRepositoryJpaImpl() {
        super(User.class);
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public void deleteById(Long id) {

    }

    @Override
    public User save(User entity) {
        if (entity.getUserId() == null) {
            return super.save(entity);
        }
        return update(entity);
    }

    public Optional<User> findByLogin(String login) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> cq = cb.createQuery(User.class);
        Root<User> root = cq.from(User.class);
        cq.where(cb.equal(root.get(User_.LOGIN), login));
        return entityManager.createQuery(cq).getResultStream().findFirst();
    }

    public List<User> findByEmailDomain(String domain) {
        return entityManager.createQuery(
                        "SELECT u FROM User u WHERE u.email LIKE :pattern", User.class)
                .setParameter("pattern", "%" + domain)
                .getResultList();
    }

    public Optional<User> findWithListings(Long id) {
        return entityManager.createQuery(
                        "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.listings WHERE u.userId = :id",
                        User.class)
                .setParameter("id", id)
                .getResultStream().findFirst();
    }

    public Optional<User> findWithFavorites(Long id) {
        Map<String, Object> hints = Map.of(
                "jakarta.persistence.fetchgraph",
                entityManager.getEntityGraph("User.favorites"));
        return Optional.ofNullable(entityManager.find(User.class, id, hints));
    }

    public List<User> findAllWithBusinessProfile() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> cq = cb.createQuery(User.class);
        Root<User> root = cq.from(User.class);
        root.fetch(User_.businessProfile, JoinType.LEFT);
        cq.select(root).distinct(true);
        return entityManager.createQuery(cq).getResultList();
    }
}