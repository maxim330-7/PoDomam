package io.github.maxim.service.serviceimpl;

import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.mapper.ListingStatusHistoryMapper;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.service.ListingStatusHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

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
    public ListingStatusHistoryDto getEntry(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Entry not found: id=" + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingStatusHistoryDto> getAllEntries() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingStatusHistoryDto> getByListing(Long listingId) {
        return dao.findByListingId(listingId).stream().map(mapping::toDto).toList();
    }
}