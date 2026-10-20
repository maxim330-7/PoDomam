package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateListingStatusHistoryDto;
import io.github.maxim.dto.ListingStatusHistoryDto;
import io.github.maxim.dto.UpdateListingStatusHistoryDto;
import io.github.maxim.dto.mapper.ListingStatusHistoryMapper;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.User;
import io.github.maxim.service.ListingStatusHistoryService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ListingStatusHistoryServiceImpl implements ListingStatusHistoryService {

    private final ListingStatusHistoryRepository dao;
    private final ListingStatusHistoryMapper mapping;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    @Autowired
    public ListingStatusHistoryServiceImpl(ListingStatusHistoryRepository dao,
                                           ListingStatusHistoryMapper mapping,
                                           ListingRepository listingRepository,
                                           UserRepository userRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingRepository = listingRepository;
        this.userRepository =userRepository;
    }

    @Override
    @Transactional
    public ListingStatusHistoryDto create(CreateListingStatusHistoryDto dto) {
        validate(dto);
        Listing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> new NoSuchElementException("Listing not found"));
        User updatedBy = userRepository.findById(dto.getUpdatedBy())
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        ListingStatusHistory entity = mapping.toEntity(dto);
        entity.setListing(listing);
        entity.setUpdatedBy(updatedBy);
        entity.setUpdatedAt(LocalDateTime.now());
        ListingStatusHistory saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public ListingStatusHistoryDto getEntry(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Entry not found: id=" + id));
    }

    @Override
    @Transactional
    public List<ListingStatusHistoryDto> getAllEntries() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public ListingStatusHistoryDto update(Long id, UpdateListingStatusHistoryDto dto) {
        ListingStatusHistory existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("History entry not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteEntry(Long id) {
        dao.deleteById(id);
    }

    private void validate(CreateListingStatusHistoryDto dto) {
        if (dto.getOldStatus() == null) {
            throw new IllegalArgumentException("oldStatus is required");
        }
        if (dto.getNewStatus() == null) {
            throw new IllegalArgumentException("newStatus is required");
        }
    }
}