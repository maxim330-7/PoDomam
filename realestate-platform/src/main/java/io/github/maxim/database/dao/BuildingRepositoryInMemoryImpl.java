package io.github.maxim.database.dao;

import io.github.maxim.database.BuildingRepository;
import io.github.maxim.entity.Building;
import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class BuildingRepositoryInMemoryImpl implements BuildingRepository {

    private final Map<Long, Building> buildingsMap = new HashMap<>();
    private long nextId = 1L;

    public BuildingRepositoryInMemoryImpl() {
        Building building1 = new Building();
        building1.setWallMaterial(WallMaterialType.BRICK);
        building1.setFloorsTotal(9);
        building1.setYearBuilt(1998);
        building1.setCountry("Россия");
        building1.setRegion("Московская область");
        building1.setLocality("Москва");
        building1.setStreet("Тверская");
        building1.setHouseNumber("12");
        building1.setElevator(ElevatorType.PASSENGER);
        building1.setParking(ParkingType.GROUND);

        Building building2 = new Building();
        building2.setWallMaterial(WallMaterialType.MONOLITHIC_BRICK);
        building2.setFloorsTotal(25);
        building2.setYearBuilt(2021);
        building2.setCountry("Россия");
        building2.setRegion("Московская область");
        building2.setLocality("Москва");
        building2.setStreet("Ленинградский проспект");
        building2.setHouseNumber("36");
        building2.setElevator(ElevatorType.BOTH);
        building2.setParking(ParkingType.UNDERGROUND);

        save(building1);
        save(building2);
    }

    @Override
    public Building save(Building entity) {
        if (entity.getBuildingId() == null) {
            entity.setBuildingId(nextId++);
        } else if (entity.getBuildingId() >= nextId) {
            nextId = entity.getBuildingId() + 1;
        }
        buildingsMap.put(entity.getBuildingId(), entity);
        return entity;
    }

    @Override
    public Optional<Building> findById(Long id) {
        return Optional.ofNullable(buildingsMap.get(id));
    }

    @Override
    public List<Building> findAll() {
        return new ArrayList<>(buildingsMap.values());
    }

    @Override
    public void deleteById(Long id) {
        buildingsMap.remove(id);
    }
}