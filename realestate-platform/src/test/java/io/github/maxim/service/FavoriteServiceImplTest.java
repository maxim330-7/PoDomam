package io.github.maxim.service;

import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.FavoriteDto;
import io.github.maxim.dto.mapper.FavoriteMapper;
import io.github.maxim.entity.Favorite;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.service.serviceimpl.FavoriteServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceImplTest {

    @Mock private FavoriteRepository favoriteRepository;
    @Mock private FavoriteMapper favoriteMapper;
    @Mock private ListingRepository listingRepository;
    @Mock private UserRepository userRepository;
    @Mock private Logger logger;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    @Test
    void create_shouldSaveFavoriteWithListingUserAndCreatedAt() {
        Long listingId = 1L;
        Long userId = 2L;

        FavoriteDto dto = new FavoriteDto();
        dto.setListingId(listingId);
        dto.setUserId(userId);

        User user = new User();
        user.setUserId(userId);
        user.setLogin("buyer");

        Listing listing = new Listing();
        listing.setListingId(listingId);
        listing.setTitle("Квартира");

        FavoriteDto expectedDto = new FavoriteDto();
        expectedDto.setListingId(listingId);
        expectedDto.setUserId(userId);

        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(favoriteRepository.save(any(Favorite.class))).thenAnswer(inv -> inv.getArgument(0));
        when(favoriteMapper.toDto(any(Favorite.class))).thenReturn(expectedDto);

        FavoriteDto result = favoriteService.create(dto);

        assertSame(expectedDto, result);

        verify(listingRepository).findById(listingId);
        verify(userRepository).findById(userId);

        ArgumentCaptor<Favorite> captor = ArgumentCaptor.forClass(Favorite.class);
        verify(favoriteRepository).save(captor.capture());
        Favorite saved = captor.getValue();

        assertSame(listing, saved.getListing(), "listing должен быть установлен");
        assertSame(user, saved.getUser(), "user должен быть установлен");
        assertNotNull(saved.getCreatedAt(), "createdAt должен быть установлен");

        verify(favoriteMapper, never()).toEntity(any());
    }

    @Test
    void getAllFavorites_usesAllFavoritesQueryAndMapsRows() {
        Favorite favorite = new Favorite();
        FavoriteDto dto = new FavoriteDto();
        when(favoriteRepository.findAll()).thenReturn(java.util.List.of(favorite));
        when(favoriteMapper.toDto(favorite)).thenReturn(dto);
        assertEquals(java.util.List.of(dto), favoriteService.getAllFavorites());
        verify(favoriteRepository).findAll();
        verify(favoriteMapper).toDto(favorite);
    }

    @Test
    void getFavoritesByUser_usesUserSpecificRepositoryQuery() {
        Favorite favorite = new Favorite();
        FavoriteDto dto = new FavoriteDto();
        when(favoriteRepository.findByUserId(12L)).thenReturn(java.util.List.of(favorite));
        when(favoriteMapper.toDto(favorite)).thenReturn(dto);
        assertEquals(java.util.List.of(dto), favoriteService.getFavoritesByUser(12L));
        verify(favoriteRepository).findByUserId(12L);
        verify(favoriteMapper).toDto(favorite);
    }

    @Test
    void deleteFavorite_deletesByListingAndUserIds() {
        favoriteService.deleteFavorite(3L, 12L);
        verify(favoriteRepository).deleteByListingIdAndUserId(3L, 12L);
    }

    @Test
    void getFavoriteCount_usesListingCountQuery() {
        when(favoriteRepository.countByListingId(3L)).thenReturn(7L);
        assertEquals(7L, favoriteService.getFavoriteCount(3L));
        verify(favoriteRepository).countByListingId(3L);
    }
}
