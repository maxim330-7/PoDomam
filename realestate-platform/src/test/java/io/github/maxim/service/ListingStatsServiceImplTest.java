package io.github.maxim.service;

import io.github.maxim.repository.ListingRepository;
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
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListingStatsServiceImplTest {
    @Mock ListingStatsRepository repository;
    @Mock ListingStatsMapper mapper;
    @Mock ListingRepository listingRepository;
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

    @Test void deleteStats_shouldDeleteByListingId() {
        service.deleteStats(11L);
        verify(repository).deleteById(11L);
    }
}
