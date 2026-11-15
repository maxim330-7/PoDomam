package io.github.maxim.repository.dao;

import io.github.maxim.entity.Building;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class BuildingDaoJpaImpl extends AbstractDao<Building, UUID> {
    public BuildingDaoJpaImpl() { super(Building.class); }
}
