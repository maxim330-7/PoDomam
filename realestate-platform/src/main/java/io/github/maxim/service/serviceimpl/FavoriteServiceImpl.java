package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.dto.FavoriteDto;
import io.github.maxim.dto.mapper.FavoriteMapper;
import io.github.maxim.entity.Favorite;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.service.FavoriteService;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteRepository dao;
    private final GenericDao<Favorite, Favorite.FavoriteId> favoriteDao;
    private final GenericDao<Listing, UUID> listingDao;
    private final GenericDao<User, UUID> userDao;
    private final FavoriteMapper mapping;
    private final Logger logger;

    @Autowired
    public FavoriteServiceImpl(FavoriteRepository dao,
                               GenericDao<Favorite, Favorite.FavoriteId> favoriteDao,
                               GenericDao<Listing, UUID> listingDao,
                               GenericDao<User, UUID> userDao,
                               FavoriteMapper mapping,
                               Logger logger) {
        this.dao = dao;
        this.favoriteDao = favoriteDao;
        this.listingDao = listingDao;
        this.userDao = userDao;
        this.mapping = mapping;
        this.logger = logger;
    }

    @Override
    @Transactional
    public FavoriteDto create(FavoriteDto dto) {
        Listing listing = listingDao.find(dto.getListingId());
        if (listing == null) {
                    logger.warn("Listing not found for favorite creation: listingId={}", dto.getListingId());
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Listing not found");
        }
        User user = userDao.find(dto.getUserId());
        if (user == null) {
                    logger.warn("User not found for favorite creation: userId={}", dto.getUserId());
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found");
        }

        Favorite entity = new Favorite();
        entity.setListing(listing);
        entity.setUser(user);
        entity.setCreatedAt(LocalDateTime.now());

        Favorite saved = favoriteDao.save(entity);
        logger.info("Favorite added: listingId={}, userId={}", listing.getListingId(), user.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public List<FavoriteDto> getAllFavorites() {
        List<FavoriteDto> favorites = favoriteDao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} favorites (all)", favorites.size());
        return favorites;
    }

    @Override
    @Transactional
    public List<FavoriteDto> getFavoritesByUser(UUID userId) {
        List<FavoriteDto> favorites = dao.findByUserId(userId).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} favorites for user: userId={}", favorites.size(), userId);
        return favorites;
    }

    @Override
    @Transactional
    public void deleteFavorite(UUID listingId, UUID userId) {
        dao.deleteByListingIdAndUserId(listingId, userId);
        logger.info("Favorite deleted: listingId={}, userId={}", listingId, userId);
    }
}
