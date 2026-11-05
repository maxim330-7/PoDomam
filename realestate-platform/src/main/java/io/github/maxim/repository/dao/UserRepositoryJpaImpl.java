package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.entity.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserRepositoryJpaImpl extends AbstractDao<User, UUID> implements UserRepository {

    public UserRepositoryJpaImpl() {
        super(User.class);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public User save(User entity) {
        if (entity.getUserId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public void deleteById(UUID id) {
        super.delete(id);
    }

    @Override
    public List<User> findAll() {
        return super.findAll();
    }

    @Override
    public List<User> findAll(int offset, int size) {
        return entityManager.createQuery("SELECT u FROM User u ORDER BY u.userId", User.class)
                .setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countAll() {
        return entityManager.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        List<User> users = entityManager.createQuery(
                        "SELECT u FROM User u WHERE u.email = :email", User.class)
                .setParameter("email", email)
                .getResultList();

        return users.stream().findFirst();
    }

    @Override
    public void restore(UUID id) {
        entityManager.createQuery(
                        "UPDATE User u SET u.deletedAt = null WHERE u.id = :id")
                .setParameter("id", id)
                .executeUpdate();
    }
}
