package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.ListingStatsDatabase;
import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.dto.mapping.ListingStatsMapping;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.service.ListingStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Component
public class ListingStatsServiceImpl implements ListingStatsService {
    private final ListingStatsDatabase dao;
    private final ListingStatsMapping mapping;

    @Autowired
    public ListingStatsServiceImpl(ListingStatsDatabase dao, ListingStatsMapping mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public ListingStatsDto create(ListingStatsDto dto) {
        ListingStats entity = mapping.toEntity(dto);
        if (entity.getImpressions() == null) entity.setImpressions(0L);
        if (entity.getViews() == null) entity.setViews(0L);
        if (entity.getUpdatedAt() == null) entity.setUpdatedAt(LocalDateTime.now());
        ListingStats saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public Optional<ListingStatsDto> getStats(Long listingId) {
        return dao.findById(listingId).map(mapping::toDto);
    }

    @Override
    public List<ListingStatsDto> getAllStats() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public ListingStatsDto incrementImpressions(Long listingId) {
        ListingStats existing = dao.findById(listingId)
                .orElseThrow(() -> new NoSuchElementException("Stats not found: listingId=" + listingId));
        existing.setImpressions(existing.getImpressions() + 1);
        existing.setUpdatedAt(LocalDateTime.now());
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public ListingStatsDto incrementViews(Long listingId) {
        ListingStats existing = dao.findById(listingId)
                .orElseThrow(() -> new NoSuchElementException("Stats not found: listingId=" + listingId));
        existing.setViews(existing.getViews() + 1);
        existing.setUpdatedAt(LocalDateTime.now());
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteStats(Long listingId) {
        dao.deleteById(listingId);
    }
}