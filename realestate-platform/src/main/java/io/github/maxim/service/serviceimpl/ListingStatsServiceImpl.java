package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.dto.mapper.ListingStatsMapper;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.service.ListingStatsService;
import org.slf4j.Logger;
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
    private final Logger logger;

    @Autowired
    public ListingStatsServiceImpl(ListingStatsRepository dao,
                                   ListingStatsMapper mapping,
                                   ListingRepository listingRepository,
                                   Logger logger) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingRepository = listingRepository;
        this.logger = logger;
    }

    @Override
    @Transactional
    public ListingStatsDto create(ListingStatsDto dto) {
        Listing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> {
                    logger.warn("Listing not found for stats creation: listingId={}", dto.getListingId());
                    return new NoSuchElementException("Listing not found: id=" + dto.getListingId());
                });

        ListingStats entity = mapping.toEntity(dto);
        entity.setListing(listing);
        if (entity.getImpressions() == null) entity.setImpressions(0L);
        if (entity.getViews() == null) entity.setViews(0L);
        if (entity.getUpdatedAt() == null) entity.setUpdatedAt(LocalDateTime.now());

        ListingStats saved = dao.save(entity);
        logger.info("Stats created: listingId={}, impressions={}, views={}",
                listing.getListingId(), saved.getImpressions(), saved.getViews());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public ListingStatsDto getStats(Long listingId) {
        return dao.findById(listingId)
                .map(mapping::toDto)
                .orElseThrow(() -> {
                    logger.warn("Stats not found: listingId={}", listingId);
                    return new NoSuchElementException("Stats not found: listingId=" + listingId);
                });
    }

    @Override
    @Transactional
    public List<ListingStatsDto> getAllStats() {
        List<ListingStatsDto> stats = dao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} stats records", stats.size());
        return stats;
    }

    @Override
    @Transactional
    public ListingStatsDto incrementImpressions(Long listingId) {
        ListingStats existing = dao.findById(listingId)
                .orElseThrow(() -> {
                    logger.warn("Stats not found for impression increment: listingId={}", listingId);
                    return new NoSuchElementException("Stats not found: listingId=" + listingId);
                });
        existing.setImpressions(existing.getImpressions() + 1);
        existing.setUpdatedAt(LocalDateTime.now());
        ListingStatsDto result = mapping.toDto(dao.save(existing));
        logger.debug("Impression incremented: listingId={}, total={}", listingId, existing.getImpressions());
        return result;
    }

    @Override
    @Transactional
    public ListingStatsDto incrementViews(Long listingId) {
        ListingStats existing = dao.findById(listingId)
                .orElseThrow(() -> {
                    logger.warn("Stats not found for view increment: listingId={}", listingId);
                    return new NoSuchElementException("Stats not found: listingId=" + listingId);
                });
        existing.setViews(existing.getViews() + 1);
        existing.setUpdatedAt(LocalDateTime.now());
        ListingStatsDto result = mapping.toDto(dao.save(existing));
        logger.debug("View incremented: listingId={}, total={}", listingId, existing.getViews());
        return result;
    }

    @Override
    @Transactional
    public void deleteStats(Long listingId) {
        if (dao.findById(listingId).isEmpty()) {
            logger.warn("Stats not found for deletion: listingId={}", listingId);
            throw new NoSuchElementException("Stats not found: listingId=" + listingId);
        }
        dao.deleteById(listingId);
        logger.info("Stats deleted: listingId={}", listingId);
    }
}