package io.github.maxim.service;

import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.mapper.ListingStatusHistoryMapper;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.service.serviceimpl.ListingStatusHistoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListingStatusHistoryServiceImplTest {
    @Mock ListingStatusHistoryRepository repository;
    @Mock ListingStatusHistoryMapper mapper;
    @Mock ListingRepository listingRepository;
    @Mock UserRepository userRepository;
    @InjectMocks ListingStatusHistoryServiceImpl service;

    @Test void getAllEntries_shouldUseHistoryRepositoryAndMapResults() {
        ListingStatusHistory entity = new ListingStatusHistory();
        ListingStatusHistoryDto dto = new ListingStatusHistoryDto();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(List.of(dto), service.getAllEntries());
        verify(repository).findAll();
        verify(mapper).toDto(entity);
    }

    @Test void deleteEntry_shouldDeleteById() {
        service.deleteEntry(12L);
        verify(repository).deleteById(12L);
    }
}
