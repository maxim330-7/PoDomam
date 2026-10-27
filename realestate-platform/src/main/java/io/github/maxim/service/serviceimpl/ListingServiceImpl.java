package io.github.maxim.service.serviceimpl;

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
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.ListingService;
import io.github.maxim.service.ListingStatusPolicy;
import io.github.maxim.service.SoftDeleteService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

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
    private final SoftDeleteService softDeleteService;

    @Autowired
    public ListingServiceImpl(ListingRepository dao,
                              ListingMapper mapping,
                              ListingStatsRepository listingStatsRepository,
                              ListingStatusHistoryRepository historyRepository,
                              ListingStatusPolicy statusPolicy,
                              UserRepository userRepository,
                              BuildingRepository buildingRepository,
                              Logger logger,
                              FavoriteRepository favoriteRepository,
                              SoftDeleteService softDeleteService) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingStatsRepository = listingStatsRepository;
        this.historyRepository = historyRepository;
        this.statusPolicy = statusPolicy;
        this.userRepository = userRepository;
        this.buildingRepository = buildingRepository;
        this.logger = logger;
        this.favoriteRepository = favoriteRepository;
        this.softDeleteService = softDeleteService;
    }

    @Override
    @Transactional
    public ListingDto create(CreateListingDto dto) {
        User seller = userRepository.findById(dto.getSellerId())
                .orElseThrow(() -> new NoSuchElementException("Seller not found: id=" + dto.getSellerId()));
        Building building = buildingRepository.findById(dto.getBuildingId())
                .orElseThrow(() -> new NoSuchElementException("Building not found: id=" + dto.getBuildingId()));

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
    public ListingDto getListing(Long id, String viewerEmail) {
        Listing listing = getOrThrow(id);

        ListingDto dto = mapping.toDto(listing);
        dto.setFavorite(favoriteRepository.existsById(id, viewerEmail));

        if (viewerEmail == null || !viewerEmail.equals(listing.getSeller().getEmail())) {
            listingStatsRepository.incrementViews(id);
        }
        return dto;
    }

    @Override
    @Transactional
    public List<ListingDto> getAllListings(String viewerEmail) {
        boolean staff = viewerEmail != null && userRepository.findByEmail(viewerEmail)
                .map(user -> user.getRole() == io.github.maxim.enums.RoleType.ADMIN
                        || user.getRole() == io.github.maxim.enums.RoleType.MODERATOR)
                .orElse(false);
        List<Listing> found = staff ? dao.findAll() : dao.findPublicListings();
        List<ListingDto> result = found.stream().map(mapping::toDto).toList();
        if (!staff) {
            listingStatsRepository.incrementImpressions(
                    found.stream().map(Listing::getListingId).toList());
        }
        return result;
    }

    @Override
    @Transactional
    public ListingDto update(Long id, UpdateListingDto dto) {
        Listing existing = getOrThrow(id);
        mapping.updateEntityFromDto(dto, existing);
        logger.info("Listing updated: id={}", id);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteListing(Long id) {
        getOrThrow(id);
        softDeleteService.deleteListing(id);
        logger.info("Listing deleted: id={}", id);
    }

    @Override
    @Transactional
    public ListingDto changeStatus(Long id, ChangeListingStatusDto dto, String actorEmail) {
        Objects.requireNonNull(dto.getStatus(), "status must not be null");

        Listing listing = getOrThrow(id);
        if (listing.getDeletedAt() != null) {
            throw new IllegalArgumentException("Deleted listing must be restored before changing its status");
        }
        User actor = userRepository.findByEmail(actorEmail)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        ListingStatusType from = listing.getStatus();
        ListingStatusType to = dto.getStatus();
        if (from == to) {
            return mapping.toDto(listing);
        }

        boolean isOwner = listing.getSeller().getUserId().equals(actor.getUserId());
        if (!statusPolicy.isAllowed(actor.getRole(), isOwner, from, to)) {
            logger.warn("Status change denied: listingId={}, userId={}, {} -> {}",
                    id, actor.getUserId(), from, to);
            throw new AccessDeniedException("Transition " + from + " -> " + to + " is not allowed");
        }

        String comment = dto.getComment() == null ? null : dto.getComment().trim();
        if (statusPolicy.requiresReason(from, to) && (comment == null || comment.isEmpty())) {
            throw new IllegalArgumentException("comment is required for " + from + " -> " + to);
        }

        listing.setStatus(to);
        Listing saved = dao.save(listing);
        recordStatusChange(saved, actor, from, to, comment);

        logger.info("Listing status changed: id={}, {} -> {}, userId={}", id, from, to, actor.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ListingDto getListingWithBuilding(Long id, String viewerEmail) {
        Listing listing = dao.findByIdWithBuilding(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
        boolean staff = viewerEmail != null && userRepository.findByEmail(viewerEmail)
                .map(user -> user.getRole() == io.github.maxim.enums.RoleType.ADMIN
                        || user.getRole() == io.github.maxim.enums.RoleType.MODERATOR)
                .orElse(false);
        if (!staff && (listing.getStatus() != ListingStatusType.ACTIVE || listing.getDeletedAt() != null
                || listing.getSeller().isBlocked() || listing.getSeller().getDeletedAt() != null)) {
            throw new org.springframework.security.access.AccessDeniedException("Listing is not public");
        }
        if (viewerEmail == null || !viewerEmail.equals(listing.getSeller().getEmail())) {
            listingStatsRepository.incrementViews(id);
        }
        ListingDto result = mapping.toDto(listing);
        result.setFavorite(favoriteRepository.existsById(id, viewerEmail));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingDto> getListingsByPriceRange(BigDecimal min, BigDecimal max) {
        if (min == null || max == null || min.compareTo(max) > 0) {
            throw new IllegalArgumentException("Invalid price range");
        }
        List<Listing> found = dao.findPublicByPriceBetween(min, max);
        listingStatsRepository.incrementImpressions(found.stream().map(Listing::getListingId).toList());
        return found.stream().map(mapping::toDto).toList();
    }

    private Listing getOrThrow(Long id) {
        return dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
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
