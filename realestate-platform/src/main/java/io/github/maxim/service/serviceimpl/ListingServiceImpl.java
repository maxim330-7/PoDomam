package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.dto.ChangeListingStatusDto;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.dto.mapper.ListingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.ListingService;
import io.github.maxim.service.ListingStatusPolicy;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.util.Pagination;

@Service
public class ListingServiceImpl implements ListingService {

    private final ListingRepository dao;
    private final ListingMapper mapping;
    private final ListingStatsRepository listingStatsRepository;
    private final ListingStatusHistoryRepository historyRepository;
    private final ListingStatusPolicy statusPolicy;
    private final UserRepository userRepository;
    private final BuildingRepository buildingRepository;
    private final Logger logger;
    private final FavoriteRepository favoriteRepository;

    @Autowired
    public ListingServiceImpl(ListingRepository dao,
                              ListingMapper mapping,
                              ListingStatsRepository listingStatsRepository,
                              ListingStatusHistoryRepository historyRepository,
                              ListingStatusPolicy statusPolicy,
                              UserRepository userRepository,
                              BuildingRepository buildingRepository,
                              Logger logger,
                              FavoriteRepository favoriteRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingStatsRepository = listingStatsRepository;
        this.historyRepository = historyRepository;
        this.statusPolicy = statusPolicy;
        this.userRepository = userRepository;
        this.buildingRepository = buildingRepository;
        this.logger = logger;
        this.favoriteRepository = favoriteRepository;
    }

    @Override
    @Transactional
    public ListingDto create(CreateListingDto dto) {
        User seller = userRepository.findById(dto.getSellerId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Seller not found: id=" + dto.getSellerId()));
        Building building = buildingRepository.findById(dto.getBuildingId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Building not found: id=" + dto.getBuildingId()));

        Listing entity = mapping.toEntity(dto);
        entity.setSeller(seller);
        entity.setBuilding(building);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setStatus(ListingStatusType.DRAFT);
        Listing saved = dao.save(entity);

        ListingStats stats = new ListingStats();
        stats.setListing(saved);
        stats.setImpressions(0L);
        stats.setViews(0L);
        stats.setUpdatedAt(LocalDateTime.now());
        listingStatsRepository.save(stats);

        logger.info("Listing created: listingId={}, sellerId={}", saved.getListingId(), seller.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public ListingDto getListing(UUID id, String viewerEmail, boolean withBuildings) {
        Listing listing;
        if (withBuildings){
            listing = dao.findByIdWithBuilding(id)
                    .orElseThrow(() -> {
                        logger.warn("Listing not found with building: id={}", id);
                        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Listing not found: id=" + id);
                    });
        } else {
            listing = dao.findById(id)
                    .orElseThrow(() -> {
                        logger.warn("Listing not found: id={}", id);
                        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Listing not found: id=" + id);
                    });
        }

        ListingDto dto = mapping.toDto(listing);
        dto.setFavorite(favoriteRepository.existsById(id, viewerEmail));

        if (viewerEmail == null || !viewerEmail.equals(listing.getSeller().getEmail())) {
            listingStatsRepository.incrementViews(id);
        }
        return dto;
    }

    @Override
    @Transactional
    public PageResponse<ListingDto> getAllListings(String viewerEmail,
                                           BigDecimal minPrice,
                                           BigDecimal maxPrice, int page, int size) {
        int offset = Pagination.offset(page, size);
        boolean staff = viewerEmail != null && userRepository.findByEmail(viewerEmail)
                .map(user -> user.getRole() == RoleType.ADMIN
                        || user.getRole() == RoleType.MODERATOR)
                .orElse(false);


        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "minPrice cannot be greater than maxPrice");
        }

        List<Listing> found;
        long total;
        if (minPrice != null || maxPrice != null){
            found = staff ? dao.findByPriceBetween(minPrice, maxPrice, offset, size)
                    : dao.findPublicByPriceBetween(minPrice, maxPrice, offset, size);
            total = staff ? dao.countByPriceBetween(minPrice, maxPrice)
                    : dao.countPublicByPriceBetween(minPrice, maxPrice);
        } else if (staff) {
            found = dao.findAll(offset, size);
            total = dao.countAll();
        } else{
            found = dao.findPublicListings(offset, size);
            total = dao.countPublicListings();
        }

        if (!staff && !found.isEmpty()) {
            listingStatsRepository.incrementImpressions(
                    found.stream().map(Listing::getListingId).toList()
            );
        }

        return new PageResponse<>(found.stream().map(mapping::toDto).toList(), page, size, total);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ListingDto> getListingsByOwner(UUID ownerId, int page, int size) {
        int offset = Pagination.offset(page, size);
        return new PageResponse<>(dao.findBySellerId(ownerId, offset, size).stream().map(mapping::toDto).toList(),
                page, size, dao.countBySellerId(ownerId));
    }

    @Override
    @Transactional
    public ListingDto update(UUID id, UpdateListingDto dto) {
        Listing existing = getOrThrow(id);
        mapping.updateEntityFromDto(dto, existing);
        if (existing.getStatus() == ListingStatusType.ACTIVE) {
            existing.setStatus(ListingStatusType.MODERATION);
        }
        logger.info("Listing updated: id={}", id);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteListing(UUID id) {
        Listing listing = getOrThrow(id);
        listing.setStatus(ListingStatusType.HIDDEN);
        dao.save(listing);
        dao.softDeleteById(id);
        logger.info("Listing deleted: id={}", id);
    }

    @Override
    @Transactional
    public ListingDto changeStatus(UUID id, ChangeListingStatusDto dto, String actorEmail) {
        Objects.requireNonNull(dto.getStatus(), "status must not be null");

        Listing listing = getOrThrow(id);
        if (listing.getDeletedAt() != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Deleted listing must be restored before changing its status");
        }
        User actor = userRepository.findByEmail(actorEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found"));

        ListingStatusType from = listing.getStatus();
        ListingStatusType to = dto.getStatus();
        if (from == to) {
            return mapping.toDto(listing);
        }

        boolean isOwner = listing.getSeller().getUserId().equals(actor.getUserId());
        if (!statusPolicy.isAllowed(actor.getRole(), isOwner, from, to)) {
            logger.warn("Status change denied: listingId={}, userId={}, {} -> {}",
                    id, actor.getUserId(), from, to);
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Transition " + from + " -> " + to + " is not allowed");
        }

        String comment = dto.getComment() == null ? null : dto.getComment().trim();
        if (statusPolicy.requiresReason(from, to) && (comment == null || comment.isEmpty())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "comment is required for " + from + " -> " + to);
        }

        listing.setStatus(to);
        Listing saved = dao.save(listing);
        recordStatusChange(saved, actor, from, to, comment);

        logger.info("Listing status changed: id={}, {} -> {}, userId={}", id, from, to, actor.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public List<ListingDto> getListingsByPriceRange(BigDecimal min, BigDecimal max) {
        if (min == null || max == null || min.compareTo(max) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Invalid price range");
        }
        List<Listing> found = dao.findPublicByPriceBetween(min, max);
        listingStatsRepository.incrementImpressions(found.stream().map(Listing::getListingId).toList());
        return found.stream().map(mapping::toDto).toList();
    }

    private Listing getOrThrow(UUID id) {
        return dao.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Listing not found: id=" + id));
    }

    private void recordStatusChange(Listing listing, User actor,
                                    ListingStatusType from, ListingStatusType to, String comment) {
        ListingStatusHistory h = new ListingStatusHistory();
        h.setListing(listing);
        h.setUpdatedBy(actor);
        h.setOldStatus(from);
        h.setNewStatus(to);
        h.setUpdatedAt(LocalDateTime.now());
        h.setDescription(comment);
        historyRepository.save(h);
    }
}
