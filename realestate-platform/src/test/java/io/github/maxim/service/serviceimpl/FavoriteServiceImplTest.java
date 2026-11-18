package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.FavoriteDto;
import io.github.maxim.dto.mapper.FavoriteMapper;
import io.github.maxim.entity.Favorite;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.FavoriteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
//Класс тестов: проверяет избранного.
class FavoriteServiceImplTest {
    private static final UUID LISTING_ID = UUID.fromString("00000000-0000-0000-0000-000000000051");
    private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000052");

    @Mock private FavoriteRepository favoriteRepository;
    @Mock private GenericDao<Favorite, Favorite.FavoriteId> favoriteDao;
    @Mock private GenericDao<Listing, UUID> listingDao;
    @Mock private GenericDao<User, UUID> userDao;
    @Mock private FavoriteMapper mapper;
    @Mock private Logger logger;
    private FavoriteServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FavoriteServiceImpl(
                favoriteRepository,
                favoriteDao,
                listingDao,
                userDao,
                mapper,
                logger
        );
    }

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldSaveFavorite_whenListingAndUserExist() {
        // Arrange
        FavoriteDto input = favoriteRequest();
        Listing listing = new Listing();
        User user = new User();
        Favorite saved = new Favorite();
        FavoriteDto expected = new FavoriteDto();
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(userDao.find(USER_ID)).thenReturn(user);
        when(favoriteDao.save(any(Favorite.class))).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(expected);

        // Act
        FavoriteDto result = service.create(input);

        // Assert
        assertSame(expected, result);
        verify(favoriteDao).save(any(Favorite.class));
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenListingDoesNotExist() {
        // Arrange
        when(listingDao.find(LISTING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(favoriteRequest()));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(userDao, never()).find(any());
        verify(favoriteDao, never()).save(any());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenUserDoesNotExist() {
        // Arrange
        when(listingDao.find(LISTING_ID)).thenReturn(new Listing());
        when(userDao.find(USER_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(favoriteRequest()));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(favoriteDao, never()).save(any());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllFavorites_shouldMapGenericDaoRows_whenFavoritesExist() {
        // Arrange
        Favorite favorite = new Favorite();
        FavoriteDto expected = new FavoriteDto();
        when(favoriteDao.findAll()).thenReturn(List.of(favorite));
        when(mapper.toDto(favorite)).thenReturn(expected);

        // Act
        List<FavoriteDto> result = service.getAllFavorites();

        // Assert
        assertEquals(List.of(expected), result);
        verify(favoriteDao).findAll();
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getFavoritesByUser_shouldUseUserSpecificRepositoryQuery_whenUserIdIsProvided() {
        // Arrange
        Favorite favorite = new Favorite();
        FavoriteDto expected = new FavoriteDto();
        when(favoriteRepository.findByUserId(USER_ID)).thenReturn(List.of(favorite));
        when(mapper.toDto(favorite)).thenReturn(expected);

        // Act
        List<FavoriteDto> result = service.getFavoritesByUser(USER_ID);

        // Assert
        assertEquals(List.of(expected), result);
        verify(favoriteRepository).findByUserId(USER_ID);
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteFavorite_shouldUseListingAndUserSpecificDeleteQuery_whenCalled() {
        // Arrange
        // Act
        service.deleteFavorite(LISTING_ID, USER_ID);

        // Assert
        verify(favoriteRepository).deleteByListingIdAndUserId(LISTING_ID, USER_ID);
    }

    private static FavoriteDto favoriteRequest() {
        FavoriteDto dto = new FavoriteDto();
        dto.setListingId(LISTING_ID);
        dto.setUserId(USER_ID);
        return dto;
    }
}
