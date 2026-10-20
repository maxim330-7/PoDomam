package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.dto.mapper.ListingStatsMapper;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.service.ListingStatsService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ListingStatsServiceImpl implements ListingStatsService {
    private final ListingStatsRepository dao;
    private final ListingStatsMapper mapping;
    private final ListingRepository listingRepository;

    @Autowired
    public ListingStatsServiceImpl(ListingStatsRepository dao,
                                   ListingStatsMapper mapping,
                                   ListingRepository listingRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingRepository = listingRepository;
    }

    @Override
    @Transactional
    public ListingStatsDto create(ListingStatsDto dto) {
        Listing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + dto.getListingId()));

        ListingStats entity = mapping.toEntity(dto);
        entity.setListing(listing); 
        if (entity.getImpressions() == null) entity.setImpressions(0L);
        if (entity.getViews() == null) entity.setViews(0L);
        if (entity.getUpdatedAt() == null) entity.setUpdatedAt(LocalDateTime.now());

        ListingStats saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public ListingStatsDto getStats(Long listingId) {
        return dao.findById(listingId)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Stats not found: listingId=" + listingId));
    }

    @Override
    @Transactional
    public List<ListingStatsDto> getAllStats() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public ListingStatsDto incrementImpressions(Long listingId) {
        ListingStats existing = dao.findById(listingId)
                .orElseThrow(() -> new NoSuchElementException("Stats not found: listingId=" + listingId));
        existing.setImpressions(existing.getImpressions() + 1);
        existing.setUpdatedAt(LocalDateTime.now());
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public ListingStatsDto incrementViews(Long listingId) {
        ListingStats existing = dao.findById(listingId)
                .orElseThrow(() -> new NoSuchElementException("Stats not found: listingId=" + listingId));
        existing.setViews(existing.getViews() + 1);
        existing.setUpdatedAt(LocalDateTime.now());
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteStats(Long listingId) {
        dao.deleteById(listingId);
    }
}