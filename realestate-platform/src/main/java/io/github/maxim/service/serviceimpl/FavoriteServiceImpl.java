package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.UserRepository;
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
import java.util.NoSuchElementException;

@Service
public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteRepository dao;
    private final FavoriteMapper mapping;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final Logger logger;

    @Autowired
    public FavoriteServiceImpl(FavoriteRepository dao,
                               FavoriteMapper mapping,
                               ListingRepository listingRepository,
                               UserRepository userRepository,
                               Logger logger) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.logger = logger;
    }

    @Override
    @Transactional
    public FavoriteDto create(FavoriteDto dto) {
        Listing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> {
                    logger.warn("Listing not found for favorite creation: listingId={}", dto.getListingId());
                    return new NoSuchElementException("Listing not found");
                });
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> {
                    logger.warn("User not found for favorite creation: userId={}", dto.getUserId());
                    return new NoSuchElementException("User not found");
                });

        Favorite entity = new Favorite();
        entity.setListing(listing);
        entity.setUser(user);
        entity.setCreatedAt(LocalDateTime.now());

        Favorite saved = dao.save(entity);
        logger.info("Favorite added: listingId={}, userId={}", listing.getListingId(), user.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public FavoriteDto getFavorite(Long listingId, Long userId) {
        return dao.findByListingIdAndUserId(listingId, userId)
                .map(mapping::toDto)
                .orElseThrow(() -> {
                    logger.warn("Favorite not found: listingId={}, userId={}", listingId, userId);
                    return new NoSuchElementException(
                            "Favorite not found: listingId=" + listingId + ", userId=" + userId);
                });
    }

    @Override
    @Transactional
    public List<FavoriteDto> getAllFavorites() {
        List<FavoriteDto> favorites = dao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} favorites (all)", favorites.size());
        return favorites;
    }

    @Override
    @Transactional
    public List<FavoriteDto> getFavoritesByUser(Long userId) {
        List<FavoriteDto> favorites = dao.findByUserId(userId).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} favorites for user: userId={}", favorites.size(), userId);
        return favorites;
    }

    @Override
    @Transactional
    public List<FavoriteDto> getFavoritesByListing(Long listingId) {
        List<FavoriteDto> favorites = dao.findByListingId(listingId).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} favorites for listing: listingId={}", favorites.size(), listingId);
        return favorites;
    }

    @Override
    @Transactional
    public void deleteFavorite(Long listingId, Long userId) {
        dao.deleteByListingIdAndUserId(listingId, userId);
        logger.info("Favorite deleted: listingId={}, userId={}", listingId, userId);
    }
}