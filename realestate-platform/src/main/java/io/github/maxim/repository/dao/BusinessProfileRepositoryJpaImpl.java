package io.github.maxim.repository.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.BusinessProfileRepository;
import io.github.maxim.entity.BusinessProfile;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class BusinessProfileRepositoryJpaImpl extends AbstractDao<BusinessProfile, Long>  implements BusinessProfileRepository {

    public BusinessProfileRepositoryJpaImpl() {
        super(BusinessProfile.class);
    }

    @Override
    public BusinessProfile save(BusinessProfile entity) {
        if (entity.getUserId() != null
                && entityManager.find(BusinessProfile.class, entity.getUserId()) != null) {
            return entityManager.merge(entity);
        }
        entityManager.persist(entity);
        return entity;
    }

    @Override
    public Optional<BusinessProfile> findById(Long id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<BusinessProfile> findAll() {
        return super.findAll();
    }

    @Override
    public void deleteById(Long id) {
        super.delete(id);
    }
}