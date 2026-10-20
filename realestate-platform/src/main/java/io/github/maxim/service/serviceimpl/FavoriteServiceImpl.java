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

    @Autowired
    public FavoriteServiceImpl(FavoriteRepository dao,
                               FavoriteMapper mapping,
                               ListingRepository listingRepository,
                               UserRepository userRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public FavoriteDto create(FavoriteDto dto) {
        Listing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> new NoSuchElementException("Listing not found"));
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        Favorite entity = new Favorite();
        entity.setListing(listing);
        entity.setUser(user);
        entity.setCreatedAt(LocalDateTime.now());

        Favorite saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public FavoriteDto getFavorite(Long listingId, Long userId) {
        return dao.findByListingIdAndUserId(listingId, userId)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException(
                        "Favorite not found: listingId=" + listingId + ", userId=" + userId));
    }

    @Override
    @Transactional
    public List<FavoriteDto> getAllFavorites() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public List<FavoriteDto> getFavoritesByUser(Long userId) {
        return dao.findByUserId(userId).stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public List<FavoriteDto> getFavoritesByListing(Long listingId) {
        return dao.findByListingId(listingId).stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public void deleteFavorite(Long listingId, Long userId) {
        dao.deleteByListingIdAndUserId(listingId, userId);
    }
}