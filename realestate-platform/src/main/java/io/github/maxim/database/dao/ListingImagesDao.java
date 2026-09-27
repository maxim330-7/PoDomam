package io.github.maxim.database.dao;

import io.github.maxim.database.ListingImagesDatabase;
import io.github.maxim.entity.ListingImages;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ListingImagesDao implements ListingImagesDatabase {

    private final Map<Long, ListingImages> imagesMap = new HashMap<>();
    private long nextId = 1L;

    public ListingImagesDao() {
        ListingImages image1 = ListingImages.builder()
                .listingId(1L)
                .imageUrl("https://cdn.example.com/listings/1/cover.jpg")
                .sortOrder(1)
                .build();

        ListingImages image2 = ListingImages.builder()
                .listingId(1L)
                .imageUrl("https://cdn.example.com/listings/1/kitchen.jpg")
                .sortOrder(2)
                .build();

        save(image1);
        save(image2);
    }

    @Override
    public ListingImages save(ListingImages entity) {
        if (entity.getImageId() == null) {
            entity.setImageId(nextId++);
        } else if (entity.getImageId() >= nextId) {
            nextId = entity.getImageId() + 1;
        }
        imagesMap.put(entity.getImageId(), entity);
        return entity;
    }

    @Override
    public Optional<ListingImages> findById(Long id) {
        return Optional.ofNullable(imagesMap.get(id));
    }

    @Override
    public List<ListingImages> findAll() {
        return new ArrayList<>(imagesMap.values());
    }

    @Override
    public List<ListingImages> findByListingId(Long listingId) {
        return imagesMap.values().stream()
                .filter(img -> Objects.equals(img.getListingId(), listingId))
                .sorted(Comparator.comparing(ListingImages::getSortOrder))
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        imagesMap.remove(id);
    }
}