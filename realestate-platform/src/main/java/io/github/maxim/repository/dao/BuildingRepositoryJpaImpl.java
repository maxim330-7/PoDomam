package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.entity.Building;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class BuildingRepositoryJpaImpl extends AbstractDao<Building, UUID> implements BuildingRepository {

    public BuildingRepositoryJpaImpl() {
        super(Building.class);
    }

    @Override
    public Building save(Building entity) {
        if (entity.getBuildingId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public Optional<Building> findById(UUID id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<Building> findAll() {
        return super.findAll();
    }

    @Override
    public void deleteById(UUID id) {
        super.delete(id);
    }
}