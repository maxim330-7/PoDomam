package io.github.maxim.database;

import io.github.maxim.entity.Buildings;

import java.util.List;
import java.util.Optional;

public interface BuildingsDatabase {
    Buildings save(Buildings entity);
    Optional<Buildings> findById(Long id);
    List<Buildings> findAll();
    void deleteById(Long id);
}