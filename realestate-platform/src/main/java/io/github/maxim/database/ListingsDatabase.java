package io.github.maxim.database;

import io.github.maxim.entity.Listings;

import java.util.List;
import java.util.Optional;

public interface ListingsDatabase {

    Listings save(Listings entity);

    Optional<Listings> findById(Long id);

    List<Listings> findAll();

    void deleteById(Long id);
}
