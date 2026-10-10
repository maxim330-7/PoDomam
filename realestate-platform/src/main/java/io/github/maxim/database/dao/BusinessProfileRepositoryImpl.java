package io.github.maxim.database.dao;

import io.github.maxim.database.BusinessProfileRepository;
import io.github.maxim.entity.BusinessProfile;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class BusinessProfileRepositoryImpl implements BusinessProfileRepository {

    private final Map<Long, BusinessProfile> businessProfilesMap = new HashMap<>();

    public BusinessProfileRepositoryImpl() {
        BusinessProfile businessUser1 = new BusinessProfile();
        businessUser1.setUserId(1L);
        businessUser1.setCompanyName("Aviasales");
        businessUser1.setInn("7802675794");

        BusinessProfile businessUser2 = new BusinessProfile();
        businessUser2.setUserId(2L);
        businessUser2.setCompanyName("Senla");
        businessUser2.setInn("11380132");
        businessUser2.setIsVerified(true);
        businessUser2.setVerifiedByUserId(3L);
        businessUser2.setVerifiedAt(LocalDateTime.parse("2026-09-26T23:41:56.615058"));

        save(businessUser1);
        save(businessUser2);
    }

    @Override
    public BusinessProfile save(BusinessProfile entity) {
        businessProfilesMap.put(entity.getUserId(), entity);
        return entity;
    }

    @Override
    public Optional<BusinessProfile> findById(Long id) {
        return Optional.ofNullable(businessProfilesMap.get(id));
    }

    @Override
    public List<BusinessProfile> findAll() {
        return new ArrayList<>(businessProfilesMap.values());
    }

    @Override
    public void deleteById(Long id) {
        businessProfilesMap.remove(id);
    }
}