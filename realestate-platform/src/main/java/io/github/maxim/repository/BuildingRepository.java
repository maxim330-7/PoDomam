package io.github.maxim.repository;

import io.github.maxim.entity.Building;

import java.util.List;
import java.util.Optional;

public interface BuildingRepository {
    Building save(Building entity);
    Optional<Building> findById(Long id);
    List<Building> findAll();
    void deleteById(Long id);
}