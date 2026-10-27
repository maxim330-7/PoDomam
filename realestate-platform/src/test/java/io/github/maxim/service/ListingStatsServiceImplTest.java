package io.github.maxim.service;

import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.dto.mapper.ListingStatsMapper;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.service.serviceimpl.ListingStatsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListingStatsServiceImplTest {
    @Mock ListingStatsRepository repository;
    @Mock ListingStatsMapper mapper;
    @Mock DialogRepository dialogRepository;
    @Mock Logger logger;
    @InjectMocks ListingStatsServiceImpl service;

    @Test void getAllStats_shouldUseListingStatsRepositoryAndMapResults() {
        ListingStats entity = new ListingStats();
        ListingStatsDto dto = new ListingStatsDto();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(List.of(dto), service.getAllStats());
        verify(repository).findAll();
        verify(mapper).toDto(entity);
    }

    @Test void getResponses_shouldCountDialogsForListing() {
        when(dialogRepository.countByListingId(11L)).thenReturn(5L);
        assertEquals(5L, service.getResponses(11L));
        verify(dialogRepository).countByListingId(11L);
    }

    @Test void getStats_shouldFindAndMapListingStats() {
        ListingStats entity = new ListingStats();
        ListingStatsDto dto = new ListingStatsDto();
        when(repository.findById(11L)).thenReturn(java.util.Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(dto, service.getStats(11L));
        verify(repository).findById(11L);
        verify(mapper).toDto(entity);
    }

    @Test void getStats_shouldFailWhenNoStatsExist() {
        when(repository.findById(11L)).thenReturn(java.util.Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.getStats(11L));
    }

    @Test void getViews_returnsMappedViewCount() {
        ListingStats entity = new ListingStats();
        ListingStatsDto dto = new ListingStatsDto();
        dto.setViews(23L);
        when(repository.findById(11L)).thenReturn(java.util.Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(23L, service.getViews(11L));
        verify(repository).findById(11L);
    }

    @Test void getCtr_calculatesPercentageFromViewsAndImpressions() {
        ListingStats entity = new ListingStats();
        ListingStatsDto dto = new ListingStatsDto();
        dto.setViews(25L);
        dto.setImpressions(100L);
        when(repository.findById(11L)).thenReturn(java.util.Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(25.0, service.getCTR(11L));
    }

    @Test void getCtr_returnsZeroWhenThereAreNoImpressions() {
        ListingStats entity = new ListingStats();
        ListingStatsDto dto = new ListingStatsDto();
        dto.setViews(3L);
        dto.setImpressions(0L);
        when(repository.findById(11L)).thenReturn(java.util.Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(0.0, service.getCTR(11L));
    }
}
