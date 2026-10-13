package io.github.maxim.database.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.database.ListingRepository;
import io.github.maxim.entity.Listing;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class ListingRepositoryJpaImpl extends AbstractDao<Listing, Long>  implements ListingRepository {


    public ListingRepositoryJpaImpl() {
        super(Listing.class);
    }

    @Override
    public Listing save(Listing entity) {
        if (entity.getListingId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public Optional<Listing> findById(Long id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<Listing> findAll() {
        return super.findAll();
    }

    @Override
    public void deleteById(Long id) {
        super.delete(id);
    }
}