package io.github.maxim.repository.dao;

import io.github.maxim.repository.GenericDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;

import java.io.Serializable;
import java.util.List;

public abstract class AbstractDao<T, PK extends Serializable> implements GenericDao<T, PK> {

    @PersistenceContext
    protected EntityManager entityManager;

    private final Class<T> type;

    protected AbstractDao(Class<T> type) {
        this.type = type;
    }

    @Override
    public T save(T entity) {
        entityManager.persist(entity);
        return entity;
    }

    @Override
    public T update(T entity) {
        return entityManager.merge(entity);
    }

    @Override
    public void delete(PK id) {
        T entity = entityManager.find(type, id);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }

    @Override
    public T find(PK id) {
        return entityManager.find(type, id);
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    @Override
    public List<T> findAll() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(type);
        cq.select(cq.from(type));
        return entityManager.createQuery(cq).getResultList();
    }
}
