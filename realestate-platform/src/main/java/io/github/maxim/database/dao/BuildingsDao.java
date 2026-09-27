package io.github.maxim.database.dao;

import io.github.maxim.database.BuildingsDatabase;
import io.github.maxim.entity.Buildings;
import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.WallMaterialType;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class BuildingsDao implements BuildingsDatabase {

    private final Map<Long, Buildings> buildingsMap = new HashMap<>();
    private long nextId = 1L;

    public BuildingsDao() {
        Buildings building1 = Buildings.builder()
                .wallMaterial(WallMaterialType.BRICK)
                .floorsTotal(9)
                .yearBuilt(1998)
                .country("Россия")
                .region("Московская область")
                .locality("Москва")
                .street("Тверская")
                .houseNumber("12")
                .elevator(ElevatorType.PASSENGER)
                .parking(ParkingType.GROUND)
                .build();

        Buildings building2 = Buildings.builder()
                .wallMaterial(WallMaterialType.MONOLITHIC_BRICK)
                .floorsTotal(25)
                .yearBuilt(2021)
                .country("Россия")
                .region("Московская область")
                .locality("Москва")
                .street("Ленинградский проспект")
                .houseNumber("36")
                .elevator(ElevatorType.BOTH)
                .parking(ParkingType.UNDERGROUND)
                .build();

        save(building1);
        save(building2);
    }

    @Override
    public Buildings save(Buildings entity) {
        if (entity.getBuildingId() == null) {
            entity.setBuildingId(nextId++);
        } else if (entity.getBuildingId() >= nextId) {
            nextId = entity.getBuildingId() + 1;
        }
        buildingsMap.put(entity.getBuildingId(), entity);
        return entity;
    }

    @Override
    public Optional<Buildings> findById(Long id) {
        return Optional.ofNullable(buildingsMap.get(id));
    }

    @Override
    public List<Buildings> findAll() {
        return new ArrayList<>(buildingsMap.values());
    }

    @Override
    public void deleteById(Long id) {
        buildingsMap.remove(id);
    }
}