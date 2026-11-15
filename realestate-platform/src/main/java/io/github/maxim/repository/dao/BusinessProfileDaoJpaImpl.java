package io.github.maxim.repository.dao;

import io.github.maxim.entity.BusinessProfile;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class BusinessProfileDaoJpaImpl extends AbstractDao<BusinessProfile, UUID> {
    public BusinessProfileDaoJpaImpl() { super(BusinessProfile.class); }
}
