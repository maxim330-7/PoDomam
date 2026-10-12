package io.github.maxim.database.dao;

import io.github.maxim.database.ListingImageRepository;
import io.github.maxim.entity.ListingImage;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class ListingImageRepositoryInMemoryImpl implements ListingImageRepository {

    private final Map<Long, ListingImage> imagesMap = new HashMap<>();
    private long nextId = 1L;

    public ListingImageRepositoryInMemoryImpl() {
        ListingImage image1 = new ListingImage();
        image1.setListingId(1L);
        image1.setImageUrl("https://cdn.example.com/listings/1/cover.jpg");
        image1.setSortOrder(1);

        ListingImage image2 = new ListingImage();
        image2.setListingId(1L);
        image2.setImageUrl("https://cdn.example.com/listings/1/kitchen.jpg");
        image2.setSortOrder(2);

        save(image1);
        save(image2);
    }

    @Override
    public ListingImage save(ListingImage entity) {
        if (entity.getImageId() == null) {
            entity.setImageId(nextId++);
        } else if (entity.getImageId() >= nextId) {
            nextId = entity.getImageId() + 1;
        }
        imagesMap.put(entity.getImageId(), entity);
        return entity;
    }

    @Override
    public Optional<ListingImage> findById(Long id) {
        return Optional.ofNullable(imagesMap.get(id));
    }

    @Override
    public List<ListingImage> findAll() {
        return new ArrayList<>(imagesMap.values());
    }

    @Override
    public List<ListingImage> findByListingId(Long listingId) {
        return imagesMap.values().stream()
                .filter(img -> Objects.equals(img.getListingId(), listingId))
                .sorted(Comparator.comparing(ListingImage::getSortOrder))
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        imagesMap.remove(id);
    }
}