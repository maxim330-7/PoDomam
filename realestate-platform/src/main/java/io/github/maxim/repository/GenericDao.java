package io.github.maxim.repository;

import java.io.Serializable;
import java.util.List;

public interface GenericDao<T, PK extends Serializable> {
    T save(T entity);
    T update(T entity);
    void delete(PK id);
    List<T> findAll();
    T find(PK id);
    void flush();
}
