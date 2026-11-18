package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.dto.PublicListingStatsDto;
import io.github.maxim.dto.mapper.ListingStatsMapper;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.security.AuthorizationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
//Класс тестов: проверяет объявлений.
class ListingStatsServiceImplTest {
    private static final UUID LISTING_ID = UUID.fromString("00000000-0000-0000-0000-000000000081");
    private static final String VIEWER_EMAIL = "viewer@example.com";

    @Mock private GenericDao<ListingStats, UUID> statsDao;
    @Mock private ListingStatsMapper mapper;
    @Mock private DialogRepository dialogRepository;
    @Mock private AuthorizationService authorization;
    @Mock private FavoriteRepository favoriteRepository;
    @Mock private org.slf4j.Logger logger;
    @InjectMocks private ListingStatsServiceImpl service;

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getStatsForViewer_shouldReturnPrivateStats_whenViewerCanReadStats() {
        // Arrange
        ListingStats stats = new ListingStats();
        ListingStatsDto dto = new ListingStatsDto();
        dto.setViews(25L);
        dto.setImpressions(100L);
        when(statsDao.find(LISTING_ID)).thenReturn(stats);
        when(authorization.canReadListingStats(LISTING_ID, VIEWER_EMAIL)).thenReturn(true);
        when(mapper.toDto(stats)).thenReturn(dto);
        when(dialogRepository.countByListingId(LISTING_ID)).thenReturn(4L);
        when(favoriteRepository.countByListingId(LISTING_ID)).thenReturn(7L);

        // Act
        Object result = service.getStatsForViewer(LISTING_ID, VIEWER_EMAIL);

        // Assert
        assertInstanceOf(ListingStatsDto.class, result);
        verify(dialogRepository).countByListingId(LISTING_ID);
        verify(favoriteRepository).countByListingId(LISTING_ID);
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void getStatsForViewer_shouldReturnPublicViewsOnly_whenViewerCannotReadFullStats() {
        // Arrange
        ListingStats stats = new ListingStats();
        stats.setViews(31L);
        when(statsDao.find(LISTING_ID)).thenReturn(stats);
        when(authorization.canReadListingStats(LISTING_ID, VIEWER_EMAIL)).thenReturn(false);

        // Act
        Object result = service.getStatsForViewer(LISTING_ID, VIEWER_EMAIL);

        // Assert
        assertEquals(31L, ((PublicListingStatsDto) result).getViews());
        verify(dialogRepository, never()).countByListingId(LISTING_ID);
        verify(favoriteRepository, never()).countByListingId(LISTING_ID);
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getStatsForViewer_shouldThrowNotFound_whenStatsDoNotExist() {
        // Arrange
        when(statsDao.find(LISTING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.getStatsForViewer(LISTING_ID, VIEWER_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @ParameterizedTest
    @CsvSource({"0,100,0.0", "25,0,0.0", "25,100,25.0"})
    void getStatsForViewer_shouldCalculateCtr_whenFullStatsAreVisible(long views, long impressions, double expectedCtr) {
        // Arrange
        ListingStats stats = new ListingStats();
        ListingStatsDto dto = new ListingStatsDto();
        dto.setViews(views);
        dto.setImpressions(impressions);
        when(statsDao.find(LISTING_ID)).thenReturn(stats);
        when(authorization.canReadListingStats(LISTING_ID, VIEWER_EMAIL)).thenReturn(true);
        when(mapper.toDto(stats)).thenReturn(dto);

        // Act
        ListingStatsDto result = (ListingStatsDto) service.getStatsForViewer(LISTING_ID, VIEWER_EMAIL);

        // Assert
        assertEquals(expectedCtr, result.getCtr());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllStats_shouldMapAllGenericDaoRows_whenStatsExist() {
        // Arrange
        ListingStats stats = new ListingStats();
        ListingStatsDto expected = new ListingStatsDto();
        when(statsDao.findAll()).thenReturn(List.of(stats));
        when(mapper.toDto(stats)).thenReturn(expected);

        // Act
        List<ListingStatsDto> result = service.getAllStats();

        // Assert
        assertEquals(List.of(expected), result);
        verify(statsDao).findAll();
    }
}
