package io.github.maxim.database.dao;

import io.github.maxim.database.FavoriteRepository;
import io.github.maxim.entity.Favorite;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class FavoriteRepositoryInMemoryImpl implements FavoriteRepository {
    private final Map<String, Favorite> favoritesMap = new HashMap<>();

    public FavoriteRepositoryInMemoryImpl() {
        Favorite favorite1 = new Favorite();
        favorite1.setListingId(1L);
        favorite1.setUserId(1L);
        save(favorite1);

        Favorite favorite2 = new Favorite();
        favorite2.setListingId(1L);
        favorite2.setUserId(2L);
        save(favorite2);
    }

    private String key(Long listingId, Long userId) {
        return listingId + ":" + userId;
    }

    @Override
    public Favorite save(Favorite entity) {
        favoritesMap.put(key(entity.getListingId(), entity.getUserId()), entity);
        return entity;
    }

    @Override
    public Optional<Favorite> findByListingIdAndUserId(Long listingId, Long userId) {
        return Optional.ofNullable(favoritesMap.get(key(listingId, userId)));
    }

    @Override
    public List<Favorite> findAll() {
        return new ArrayList<>(favoritesMap.values());
    }

    @Override
    public List<Favorite> findByUserId(Long userId) {
        return favoritesMap.values().stream()
                .filter(f -> f.getUserId().equals(userId))
                .toList();
    }

    @Override
    public List<Favorite> findByListingId(Long listingId) {
        return favoritesMap.values().stream()
                .filter(f -> f.getListingId().equals(listingId))
                .toList();
    }

    @Override
    public void deleteByListingIdAndUserId(Long listingId, Long userId) {
        favoritesMap.remove(key(listingId, userId));
    }
}