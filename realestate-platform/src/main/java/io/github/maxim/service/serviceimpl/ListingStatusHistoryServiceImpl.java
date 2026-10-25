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
import org.slf4j.Logger;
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
    private final Logger logger;

    @Autowired
    public ListingStatusHistoryServiceImpl(ListingStatusHistoryRepository dao,
                                           ListingStatusHistoryMapper mapping,
                                           ListingRepository listingRepository,
                                           UserRepository userRepository,
                                           Logger logger) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.logger = logger;
    }

    @Override
    @Transactional
    public ListingStatusHistoryDto create(CreateListingStatusHistoryDto dto) {
        validate(dto);
        Listing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> {
                    logger.warn("Listing not found for status history creation: listingId={}", dto.getListingId());
                    return new NoSuchElementException("Listing not found");
                });
        User updatedBy = userRepository.findById(dto.getUpdatedBy())
                .orElseThrow(() -> {
                    logger.warn("User not found for status history creation: userId={}", dto.getUpdatedBy());
                    return new NoSuchElementException("User not found");
                });

        ListingStatusHistory entity = mapping.toEntity(dto);
        entity.setListing(listing);
        entity.setUpdatedBy(updatedBy);
        entity.setUpdatedAt(LocalDateTime.now());
        ListingStatusHistory saved = dao.save(entity);

        logger.info("Status history recorded: logId={}, listingId={}, oldStatus={}, newStatus={}, updatedBy={}",
                saved.getLogId(), listing.getListingId(), dto.getOldStatus(), dto.getNewStatus(), updatedBy.getUserId());

        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public ListingStatusHistoryDto getEntry(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> {
                    logger.warn("Status history entry not found: id={}", id);
                    return new NoSuchElementException("Entry not found: id=" + id);
                });
    }

    @Override
    @Transactional
    public List<ListingStatusHistoryDto> getAllEntries() {
        List<ListingStatusHistoryDto> entries = dao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} status history entries", entries.size());
        return entries;
    }

    @Override
    @Transactional
    public ListingStatusHistoryDto update(Long id, UpdateListingStatusHistoryDto dto) {
        ListingStatusHistory existing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Status history entry not found for update: id={}", id);
                    return new NoSuchElementException("History entry not found: id=" + id);
                });
        mapping.updateEntityFromDto(dto, existing);
        ListingStatusHistoryDto result = mapping.toDto(dao.save(existing));
        logger.info("Status history entry updated: id={}", id);
        return result;
    }

    @Override
    @Transactional
    public void deleteEntry(Long id) {
        if (dao.findById(id).isEmpty()) {
            logger.warn("Status history entry not found for deletion: id={}", id);
            throw new NoSuchElementException("History entry not found: id=" + id);
        }
        dao.deleteById(id);
        logger.info("Status history entry deleted: id={}", id);
    }

    private void validate(CreateListingStatusHistoryDto dto) {
        if (dto.getOldStatus() == null) {
            logger.warn("Status history validation failed: oldStatus is required");
            throw new IllegalArgumentException("oldStatus is required");
        }
        if (dto.getNewStatus() == null) {
            logger.warn("Status history validation failed: newStatus is required");
            throw new IllegalArgumentException("newStatus is required");
        }
    }
}