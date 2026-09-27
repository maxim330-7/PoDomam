package io.github.maxim.database.dao;

import io.github.maxim.database.FavoritesDatabase;
import io.github.maxim.entity.Favorites;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class FavoritesDao implements FavoritesDatabase {
    private final Map<String, Favorites> favoritesMap = new HashMap<>();

    public FavoritesDao() {
        save(Favorites.builder().listingId(1L).userId(1L).build());
        save(Favorites.builder().listingId(1L).userId(2L).build());
    }

    private String key(Long listingId, Long userId) {
        return listingId + ":" + userId;
    }

    @Override
    public Favorites save(Favorites entity) {
        favoritesMap.put(key(entity.getListingId(), entity.getUserId()), entity);
        return entity;
    }

    @Override
    public Optional<Favorites> findByListingIdAndUserId(Long listingId, Long userId) {
        return Optional.ofNullable(favoritesMap.get(key(listingId, userId)));
    }

    @Override
    public List<Favorites> findAll() {
        return new ArrayList<>(favoritesMap.values());
    }

    @Override
    public List<Favorites> findByUserId(Long userId) {
        return favoritesMap.values().stream()
                .filter(f -> f.getUserId().equals(userId))
                .toList();
    }

    @Override
    public List<Favorites> findByListingId(Long listingId) {
        return favoritesMap.values().stream()
                .filter(f -> f.getListingId().equals(listingId))
                .toList();
    }

    @Override
    public void deleteByListingIdAndUserId(Long listingId, Long userId) {
        favoritesMap.remove(key(listingId, userId));
    }
}