package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.AbstractDao;
import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.entity.ListingImage;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class ListingImageRepositoryJpaImpl extends AbstractDao<ListingImage, UUID>  implements ListingImageRepository {

    public ListingImageRepositoryJpaImpl() {
        super(ListingImage.class);
    }

    @Override
    public ListingImage save(ListingImage entity) {
        if (entity.getImageId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public Optional<ListingImage> findById(UUID id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public List<ListingImage> findAll() {
        return super.findAll();
    }

    @Override
    public List<ListingImage> findByListingId(UUID listingId) {
        return entityManager
                .createQuery("SELECT l FROM ListingImage l WHERE l.listing.listingId = :listingId ORDER BY l.sortOrder", ListingImage.class)
                .setParameter("listingId", listingId)
                .getResultList();
    }

    @Override
    public void deleteById(UUID id) {
        super.delete(id);
    }
}