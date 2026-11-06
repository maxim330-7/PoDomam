package io.github.maxim.repository;

import io.github.maxim.entity.BusinessProfile;

import java.util.List;
import java.util.Optional;

public interface BusinessProfileRepository {
    BusinessProfile save(BusinessProfile entity);
    Optional<BusinessProfile> findById(Long id);
    List<BusinessProfile> findAll();
    void deleteById(Long id);
}