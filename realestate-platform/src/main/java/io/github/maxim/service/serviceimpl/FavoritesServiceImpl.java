package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.FavoritesDatabase;
import io.github.maxim.dto.FavoritesDto;
import io.github.maxim.dto.mapping.FavoritesMapping;
import io.github.maxim.entity.Favorites;
import io.github.maxim.service.FavoritesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class FavoritesServiceImpl implements FavoritesService {
    private final FavoritesDatabase dao;
    private final FavoritesMapping mapping;

    @Autowired
    public FavoritesServiceImpl(FavoritesDatabase dao, FavoritesMapping mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public FavoritesDto create(FavoritesDto dto) {
        Favorites entity = mapping.toEntity(dto);
        Favorites saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public Optional<FavoritesDto> getFavorite(Long listingId, Long userId) {
        return dao.findByListingIdAndUserId(listingId, userId).map(mapping::toDto);
    }

    @Override
    public List<FavoritesDto> getAllFavorites() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public List<FavoritesDto> getFavoritesByUser(Long userId) {
        return dao.findByUserId(userId).stream().map(mapping::toDto).toList();
    }

    @Override
    public List<FavoritesDto> getFavoritesByListing(Long listingId) {
        return dao.findByListingId(listingId).stream().map(mapping::toDto).toList();
    }

    @Override
    public void deleteFavorite(Long listingId, Long userId) {
        dao.deleteByListingIdAndUserId(listingId, userId);
    }
}