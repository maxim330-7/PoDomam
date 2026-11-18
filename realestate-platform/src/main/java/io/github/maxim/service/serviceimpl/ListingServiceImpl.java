package io.github.maxim.service.serviceimpl;

import java.util.UUID;

import io.github.maxim.dto.ListingFilterDto;
import io.github.maxim.dto.mapper.BuildingMapper;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.repository.GenericDao;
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
import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.ListingService;
import io.github.maxim.service.ListingStatusPolicy;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.util.Pagination;

@Service
public class ListingServiceImpl implements ListingService {

    private final ListingRepository dao;
    private final GenericDao<Listing, UUID> listingDao;
    private final GenericDao<User, UUID> userDao;
    private final GenericDao<Building, UUID> buildingDao;
    private final GenericDao<ListingStats, UUID> statsDao;
    private final GenericDao<ListingStatusHistory, UUID> historyDao;
    private final ListingMapper mapping;
    private final ListingStatsRepository listingStatsRepository;
    private final ListingStatusPolicy statusPolicy;
    private final UserRepository userRepository;
    private final Logger logger;
    private final FavoriteRepository favoriteRepository;
    private final BuildingMapper buildingMapper;

    @Autowired
    public ListingServiceImpl(ListingRepository dao,
                              GenericDao<Listing, UUID> listingDao,
                              GenericDao<User, UUID> userDao,
                              GenericDao<Building, UUID> buildingDao,
                              GenericDao<ListingStats, UUID> statsDao,
                              GenericDao<ListingStatusHistory, UUID> historyDao,
                              ListingMapper mapping,
                              ListingStatsRepository listingStatsRepository,
                              ListingStatusPolicy statusPolicy,
                              UserRepository userRepository,
                              Logger logger,
                              FavoriteRepository favoriteRepository,
                              BuildingMapper buildingMapper) {
        this.dao = dao;
        this.listingDao = listingDao;
        this.userDao = userDao;
        this.buildingDao = buildingDao;
        this.statsDao = statsDao;
        this.historyDao = historyDao;
        this.mapping = mapping;
        this.listingStatsRepository = listingStatsRepository;
        this.statusPolicy = statusPolicy;
        this.userRepository = userRepository;
        this.logger = logger;
        this.favoriteRepository = favoriteRepository;
        this.buildingMapper = buildingMapper;
    }

    @Override
    @Transactional
    public ListingDto create(CreateListingDto dto, UUID sellerId) {
        User seller = userDao.find(sellerId);
        if (seller == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Seller not found: id=" + sellerId);
        }
        Building building = buildingDao.find(dto.getBuildingId());
        if (building == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Building not found: id=" + dto.getBuildingId());
        }

        validateHouseUniquenessAndDetails(dto, building);

        Listing entity = mapping.toEntity(dto);
        entity.setSeller(seller);
        entity.setBuilding(building);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setStatus(ListingStatusType.DRAFT);

        if (dto.getPropertyType() == PropertyType.HOUSE) {
            entity.setAddressDetails(null);
        }

        Listing saved = listingDao.save(entity);

        ListingStats stats = new ListingStats();
        stats.setListing(saved);
        stats.setImpressions(0L);
        stats.setViews(0L);
        stats.setUpdatedAt(LocalDateTime.now());
        statsDao.save(stats);

        logger.info("Listing created: listingId={}, sellerId={}", saved.getListingId(), seller.getUserId());
        return mapping.toDto(saved);
    }

    private void validateHouseUniquenessAndDetails(CreateListingDto dto, Building building) {
        if (dto.getPropertyType() == PropertyType.HOUSE) {

            boolean exists = dao.existsByBuildingIdAndPropertyType(
                    building.getBuildingId(), PropertyType.HOUSE);

            if (exists) {
                throw new ApiException(HttpStatus.CONFLICT, "CONFLICT",
                        "Объявление для этого частного дома уже существует");
            }
        }
    }

    @Override
    @Transactional
    public ListingDto getListing(UUID id, String viewerEmail, boolean withBuildings) {
        Listing listing;
        if (withBuildings) {
            listing = dao.findByIdWithBuilding(id)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Listing not found: id=" + id));
        } else {
            listing = listingDao.find(id);
            if (listing == null) throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Listing not found: id=" + id);
        }

        ListingDto dto = mapping.toDto(listing);
        dto.setFavorite(favoriteRepository.existsById(id, viewerEmail));

        if (withBuildings) {
            enrichWithBuilding(dto, listing, buildingMapper);
        }

        if (viewerEmail == null || !viewerEmail.equals(listing.getSeller().getEmail())) {
            listingStatsRepository.incrementViews(id);
        }
        return dto;
    }


    private void enrichWithBuilding(ListingDto dto, Listing entity, BuildingMapper buildingMapper) {
        if (dto == null || entity == null || entity.getBuilding() == null) return;

        Building building = entity.getBuilding();

        dto.setBuilding(buildingMapper.toDto(building));
    }

    @Override
    @Transactional(readOnly = true)
    public Listing getListingEntityWithBuilding(UUID id) {
        return dao.findByIdWithBuilding(id)
                .orElseThrow(() -> {
                    logger.warn("Listing not found with building: id={}", id);
                    return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Listing not found: id=" + id);
                });
    }

    @Override
    @Transactional
    public PageResponse<ListingDto> getAllListings(String viewerEmail, ListingFilterDto filter, int page, int size) {
        int offset = Pagination.offset(page, size);
        boolean staff = viewerEmail != null && userRepository.findByEmail(viewerEmail)
                .map(user -> user.getRole() == RoleType.ADMIN || user.getRole() == RoleType.MODERATOR)
                .orElse(false);
        boolean onlyPublic = !staff;

        if (filter.getMinPrice() != null && filter.getMaxPrice() != null
                && filter.getMinPrice().compareTo(filter.getMaxPrice()) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "minPrice cannot be greater than maxPrice");
        }

        if (filter.getMinTotalArea() != null && filter.getMaxTotalArea() != null
        && filter.getMinTotalArea().compareTo(filter.getMaxTotalArea()) > 0){
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "minTotalArea cannot be greater than maxTotalArea");
        }

        if (filter.getMinKitchenArea() != null && filter.getMaxKitchenArea() != null
                && filter.getMinKitchenArea().compareTo(filter.getMaxKitchenArea()) > 0){
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "minKitchenArea cannot be greater than maxKitchenArea");
        }

        if (filter.getMinLivingArea() != null && filter.getMaxLivingArea() != null
                && filter.getMinLivingArea().compareTo(filter.getMaxLivingArea()) > 0){
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "minLivingArea cannot be greater than maxLivingArea");
        }

        List<Listing> found = dao.search(filter, onlyPublic, offset, size);
        long total = dao.countSearch(filter, onlyPublic);

        if (onlyPublic && !found.isEmpty()) {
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
        return mapping.toDto(listingDao.update(existing));
    }

    @Override
    @Transactional
    public void deleteListing(UUID id, UUID deletedById) {
        Listing listing = getOrThrow(id);
        if (listing.getDeletedAt() != null) {
            return;
        }
        listing.setStatus(ListingStatusType.HIDDEN);
        listing.setDeletedAt(LocalDateTime.now());
        if (deletedById != null) {
            User deletedBy = userDao.find(deletedById);
            if (deletedBy == null) {
                throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: id=" + deletedById);
            }
            listing.setDeletedBy(deletedBy);
        }
        listingDao.update(listing);
        logger.info("Listing soft-deleted: id={}", id);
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
        Listing saved = listingDao.update(listing);
        recordStatusChange(saved, actor, from, to, comment);

        logger.info("Listing status changed: id={}, {} -> {}, userId={}", id, from, to, actor.getUserId());
        return mapping.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ListingDto> getModerationQueue(int page, int size) {
        int offset = Pagination.offset(page, size);
        List<Listing> found = dao.findModerationQueue(offset, size);
        long total = dao.countModerationQueue();

        return new PageResponse<>(found.stream().map(mapping::toDto).toList(), page, size, total);
    }

    private Listing getOrThrow(UUID id) {
        Listing listing = listingDao.find(id);
        if (listing == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Listing not found: id=" + id);
        }
        return listing;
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
        historyDao.save(h);
    }
}
