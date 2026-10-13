package io.github.maxim.database.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.database.BusinessProfileRepository;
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
        if (entity.getUserId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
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