package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.mapper.ListingStatusHistoryMapper;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.service.ListingStatusHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ListingStatusHistoryServiceImpl implements ListingStatusHistoryService {

    private final ListingStatusHistoryRepository dao;
    private final ListingStatusHistoryMapper mapping;

    @Autowired
    public ListingStatusHistoryServiceImpl(ListingStatusHistoryRepository dao,
                                           ListingStatusHistoryMapper mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    @Transactional(readOnly = true)
    public ListingStatusHistoryDto getEntry(UUID id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Entry not found: id=" + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingStatusHistoryDto> getAllEntries() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingStatusHistoryDto> getByListing(UUID listingId) {
        return dao.findByListingId(listingId).stream().map(mapping::toDto).toList();
    }
}
