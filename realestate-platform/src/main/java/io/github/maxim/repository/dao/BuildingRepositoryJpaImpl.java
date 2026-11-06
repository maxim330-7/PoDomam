package io.github.maxim.repository.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.entity.Building;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class BuildingRepositoryJpaImpl extends AbstractDao<Building, Long> implements BuildingRepository {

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
    public Optional<Building> findById(Long id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<Building> findAll() {
        return super.findAll();
    }

    @Override
    public void deleteById(Long id) {
        super.delete(id);
    }
}