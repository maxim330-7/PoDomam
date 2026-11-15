package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.entity.ListingStatusHistory;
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

    private final ListingStatusHistoryRepository repository;
    private final GenericDao<ListingStatusHistory, UUID> dao;
    private final ListingStatusHistoryMapper mapping;

    @Autowired
    public ListingStatusHistoryServiceImpl(ListingStatusHistoryRepository repository,
                                           GenericDao<ListingStatusHistory, UUID> dao,
                                           ListingStatusHistoryMapper mapping) {
        this.repository = repository;
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    @Transactional(readOnly = true)
    public ListingStatusHistoryDto getEntry(UUID id) {
        ListingStatusHistory entry = dao.find(id);
        if (entry == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Entry not found: id=" + id);
        }
        return mapping.toDto(entry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingStatusHistoryDto> getAllEntries() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingStatusHistoryDto> getByListing(UUID listingId) {
        return repository.findByListingId(listingId).stream().map(mapping::toDto).toList();
    }
}
