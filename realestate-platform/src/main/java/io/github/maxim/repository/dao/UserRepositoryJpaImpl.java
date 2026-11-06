package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.repository.UserRepository;
import io.github.maxim.entity.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public class UserRepositoryJpaImpl extends AbstractDao<User, UUID> implements UserRepository {

    public UserRepositoryJpaImpl() { super(User.class); }

    @Override
    public Optional<User> findByEmail(String email) {
        return entityManager.createQuery("SELECT u FROM User u WHERE u.email = :email AND u.deletedAt IS NULL", User.class)
                .setParameter("email", email).getResultList().stream().findFirst();
    }

    @Override
    public Optional<User> findByEmailIncludingDeleted(String email) {
        return entityManager.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                .setParameter("email", email).getResultList().stream().findFirst();
    }

    @Override
    public boolean existsByLogin(String login) {
        Long count = entityManager
                .createQuery("SELECT COUNT(u) FROM User u WHERE u.login = :login AND u.deletedAt IS NULL", Long.class)
                .setParameter("login", login)
                .getSingleResult();
        return count > 0;
    }

    @Override
    public List<User> findAll(int offset, int size) {
        return entityManager.createQuery("SELECT u FROM User u WHERE u.deletedAt IS NULL ORDER BY u.userId", User.class)
                .setFirstResult(offset).setMaxResults(size).getResultList();
    }

    @Override
    public long countAll() {
        return entityManager.createQuery("SELECT COUNT(u) FROM User u WHERE u.deletedAt IS NULL", Long.class).getSingleResult();
    }
}
