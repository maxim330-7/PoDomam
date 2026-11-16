package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.dto.PublicListingStatsDto;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.dto.ListingStatsDto;
import io.github.maxim.dto.mapper.ListingStatsMapper;
import io.github.maxim.security.AuthorizationService;
import io.github.maxim.service.ListingStatsService;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListingStatsServiceImpl implements ListingStatsService {
    private final GenericDao<ListingStats, UUID> dao;
    private final ListingStatsMapper mapping;
    private final Logger logger;
    private final DialogRepository dialogRepository;
    private final AuthorizationService authorization;
    private final FavoriteRepository favoriteRepository;

    @Autowired
    public ListingStatsServiceImpl(GenericDao<ListingStats, UUID> dao,
                                   ListingStatsMapper mapping,
                                   Logger logger,
                                   DialogRepository dialogRepository,
                                   AuthorizationService authorization,
                                   FavoriteRepository favoriteRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.logger = logger;
        this.dialogRepository = dialogRepository;
        this.authorization = authorization;
        this.favoriteRepository = favoriteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Object getStatsForViewer(UUID listingId, String email) {
        ListingStats stats = dao.find(listingId);
        if (stats == null) {
                    logger.warn("Stats not found: listingId={}", listingId);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Статистика для объявления не найдена");
        }

        if (authorization.canReadListingStats(listingId, email)) {
            ListingStatsDto dto = mapping.toDto(stats);

            long views = dto.getViews();
            double ctr = (views == 0 || dto.getImpressions() == 0)
                    ? 0.0
                    : ((double) views / dto.getImpressions()) * 100.0;

            dto.setCtr(ctr);
            dto.setResponses(dialogRepository.countByListingId(listingId));

            long count = favoriteRepository.countByListingId(listingId);
            logger.debug("Favorite count for listing: listingId={}, count={}", listingId, count);
            dto.setFavoriteCount(count);

            return dto;
        }

        return new PublicListingStatsDto(stats.getViews());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingStatsDto> getAllStats() {
        List<ListingStatsDto> stats = dao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} stats records", stats.size());
        return stats;
    }
}
