package io.github.maxim.repository.dao;

import java.util.UUID;

import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.entity.ListingImage;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class ListingImageRepositoryJpaImpl extends AbstractDao<ListingImage, UUID> implements ListingImageRepository {

    public ListingImageRepositoryJpaImpl() { super(ListingImage.class); }

    @Override
    public List<ListingImage> findByListingId(UUID listingId) {
        return entityManager
                .createQuery("SELECT l FROM ListingImage l WHERE l.listing.listingId = :listingId AND l.listing.deletedAt IS NULL ORDER BY l.sortOrder", ListingImage.class)
                .setParameter("listingId", listingId)
                .getResultList();
    }

}
