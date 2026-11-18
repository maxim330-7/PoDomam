package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.mapper.ListingStatusHistoryMapper;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
//Класс тестов: проверяет объявлений.
class ListingStatusHistoryServiceImplTest {
    private static final UUID HISTORY_ID = UUID.fromString("00000000-0000-0000-0000-000000000091");
    private static final UUID LISTING_ID = UUID.fromString("00000000-0000-0000-0000-000000000092");

    @Mock private ListingStatusHistoryRepository repository;
    @Mock private GenericDao<ListingStatusHistory, UUID> historyDao;
    @Mock private ListingStatusHistoryMapper mapper;
    @InjectMocks private ListingStatusHistoryServiceImpl service;

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getEntry_shouldReturnMappedHistory_whenEntryExists() {
        // Arrange
        ListingStatusHistory entry = new ListingStatusHistory();
        ListingStatusHistoryDto expected = new ListingStatusHistoryDto();
        when(historyDao.find(HISTORY_ID)).thenReturn(entry);
        when(mapper.toDto(entry)).thenReturn(expected);

        // Act
        ListingStatusHistoryDto result = service.getEntry(HISTORY_ID);

        // Assert
        assertSame(expected, result);
        verify(historyDao).find(HISTORY_ID);
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getEntry_shouldThrowNotFound_whenEntryDoesNotExist() {
        // Arrange
        when(historyDao.find(HISTORY_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getEntry(HISTORY_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllEntries_shouldMapGenericDaoResults_whenEntriesExist() {
        // Arrange
        ListingStatusHistory entry = new ListingStatusHistory();
        ListingStatusHistoryDto expected = new ListingStatusHistoryDto();
        when(historyDao.findAll()).thenReturn(List.of(entry));
        when(mapper.toDto(entry)).thenReturn(expected);

        // Act
        List<ListingStatusHistoryDto> result = service.getAllEntries();

        // Assert
        assertEquals(List.of(expected), result);
        verify(historyDao).findAll();
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getByListing_shouldUseListingSpecificRepositoryQuery_whenListingIdIsProvided() {
        // Arrange
        ListingStatusHistory entry = new ListingStatusHistory();
        ListingStatusHistoryDto expected = new ListingStatusHistoryDto();
        when(repository.findByListingId(LISTING_ID)).thenReturn(List.of(entry));
        when(mapper.toDto(entry)).thenReturn(expected);

        // Act
        List<ListingStatusHistoryDto> result = service.getByListing(LISTING_ID);

        // Assert
        assertEquals(List.of(expected), result);
        verify(repository).findByListingId(LISTING_ID);
    }
}
