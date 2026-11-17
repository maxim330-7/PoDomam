package io.github.maxim.repository;

import io.github.maxim.dto.BuildingFilterDto;
import io.github.maxim.entity.Building;

import java.util.List;
import java.util.Optional;

public interface BuildingRepository {
    List<Building> search(BuildingFilterDto filter, int offset, int size);
    long countSearch(BuildingFilterDto filter);
    Optional<Building> findByAddress(String country, String region, String locality, String street, String houseNumber);
}
