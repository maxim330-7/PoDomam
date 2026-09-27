package io.github.maxim.database;

import io.github.maxim.entity.BusinessProfiles;

import java.util.List;
import java.util.Optional;

public interface BusinessProfilesDatabase {
    BusinessProfiles save(BusinessProfiles entity);
    Optional<BusinessProfiles> findById(Long id);
    List<BusinessProfiles> findAll();
    void deleteById(Long id);
}