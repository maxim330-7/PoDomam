package io.github.maxim.service.serviceimpl;


import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.dto.mapper.ListingStatsMapper;
import io.github.maxim.service.ListingStatsService;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ListingStatsServiceImpl implements ListingStatsService {
    private final ListingStatsRepository dao;
    private final ListingStatsMapper mapping;
    private final Logger logger;
    private final DialogRepository dialogRepository;

    @Autowired
    public ListingStatsServiceImpl(ListingStatsRepository dao,
                                   ListingStatsMapper mapping,
                                   Logger logger,
                                   DialogRepository dialogRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.logger = logger;
        this.dialogRepository = dialogRepository;
    }

    @Override
    @Transactional(readOnly = true)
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
    public Long getViews(Long listingId){
        ListingStatsDto dto = getStats(listingId);
        return dto.getViews();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingStatsDto> getAllStats() {
        List<ListingStatsDto> stats = dao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} stats records", stats.size());
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public double getCTR(Long listingId){
        ListingStatsDto dto = getStats(listingId);
        long views = dto.getViews();
        if (views == 0 || dto.getImpressions() == 0) return 0.0;
        return ((double) views / dto.getImpressions()) * 100.0;
    }

    @Override
    @Transactional(readOnly = true)
    public long getResponses(Long listingId) {
        return dialogRepository.countByListingId(listingId);
    }
}
