package io.github.maxim.database.dao;

import io.github.maxim.database.BusinessProfilesDatabase;
import io.github.maxim.entity.BusinessProfiles;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class BusinessProfilesDao implements BusinessProfilesDatabase {

    private final Map<Long, BusinessProfiles> businessProfilesMap = new HashMap<>();

    public BusinessProfilesDao() {
        BusinessProfiles businessUser1 = BusinessProfiles.builder()
                .userId(1L)
                .companyName("Aviasales")
                .inn("7802675794")
                .build();

        BusinessProfiles businessUser2 = BusinessProfiles.builder()
                .userId(2L)
                .companyName("Senla")
                .inn("11380132")
                .isVerified(true)
                .verifiedBy(3L)
                .verifiedAt(LocalDateTime.parse("2026-09-26T23:41:56.615058"))
                .build();

        save(businessUser1);
        save(businessUser2);
    }

    @Override
    public BusinessProfiles save(BusinessProfiles entity) {
        Objects.requireNonNull(entity.getUserId(), "userId must not be null");
        businessProfilesMap.put(entity.getUserId(), entity);
        return entity;
    }

    @Override
    public Optional<BusinessProfiles> findById(Long id) {
        return Optional.ofNullable(businessProfilesMap.get(id));
    }

    @Override
    public List<BusinessProfiles> findAll() {
        return new ArrayList<>(businessProfilesMap.values());
    }

    @Override
    public void deleteById(Long id) {
        businessProfilesMap.remove(id);
    }
}