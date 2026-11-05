package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.BusinessProfile;

import java.util.List;
import java.util.Optional;

public interface BusinessProfileRepository {
    BusinessProfile save(BusinessProfile entity);
    Optional<BusinessProfile> findById(UUID id);
    List<BusinessProfile> findAll();
    void deleteById(UUID id);
}