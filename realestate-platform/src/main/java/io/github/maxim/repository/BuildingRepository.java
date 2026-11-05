package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.Building;

import java.util.List;
import java.util.Optional;

public interface BuildingRepository {
    Building save(Building entity);
    Optional<Building> findById(UUID id);
    List<Building> findAll();
    void deleteById(UUID id);
}