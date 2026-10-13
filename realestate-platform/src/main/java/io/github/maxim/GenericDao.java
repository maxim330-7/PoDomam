package io.github.maxim;

import java.io.Serializable;
import java.util.List;

public interface GenericDao<T, PK extends Serializable> {
    public PK save(T entity);
    public T update(T entity);
    public void delete(PK id);
    public List<T> findAll();
    public T find(PK id);
}
