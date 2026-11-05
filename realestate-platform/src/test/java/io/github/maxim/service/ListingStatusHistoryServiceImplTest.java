package io.github.maxim.service;

import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.mapper.ListingStatusHistoryMapper;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.service.serviceimpl.ListingStatusHistoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingStatusHistoryServiceImplTest {
    @Mock ListingStatusHistoryRepository repository;
    @Mock ListingStatusHistoryMapper mapper;
    @InjectMocks ListingStatusHistoryServiceImpl service;

    @Test
    void getEntry_usesHistoryRepositoryAndMapsEntity() {
        ListingStatusHistory entity = new ListingStatusHistory();
        ListingStatusHistoryDto dto = new ListingStatusHistoryDto();
        when(repository.findById(io.github.maxim.TestIds.id(12))).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(dto, service.getEntry(io.github.maxim.TestIds.id(12)));
        verify(repository).findById(io.github.maxim.TestIds.id(12));
        verify(mapper).toDto(entity);
    }

    @Test
    void getAllEntries_usesHistoryRepositoryAndMapsResults() {
        ListingStatusHistory entity = new ListingStatusHistory();
        ListingStatusHistoryDto dto = new ListingStatusHistoryDto();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(List.of(dto), service.getAllEntries());
        verify(repository).findAll();
        verify(mapper).toDto(entity);
    }

    @Test
    void getByListing_usesListingSpecificRepositoryMethod() {
        ListingStatusHistory entity = new ListingStatusHistory();
        ListingStatusHistoryDto dto = new ListingStatusHistoryDto();
        when(repository.findByListingId(io.github.maxim.TestIds.id(4))).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        assertEquals(List.of(dto), service.getByListing(io.github.maxim.TestIds.id(4)));
        verify(repository).findByListingId(io.github.maxim.TestIds.id(4));
        verify(mapper).toDto(entity);
    }
}
