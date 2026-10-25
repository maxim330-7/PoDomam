package io.github.maxim.service.serviceimpl;

import io.github.maxim.entity.ListingStats;
import io.github.maxim.enums.RoleType;
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.dto.mapper.ListingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.service.ListingService;
import org.slf4j.Logger;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class ListingServiceImpl implements ListingService {

    private final ListingRepository dao;
    private final ListingMapper mapping;
    private final ListingStatusHistoryRepository listingStatusHistoryRepository;
    private final ListingStatsRepository listingStatsRepository;
    private final UserRepository userRepository;
    private final BuildingRepository buildingRepository;
    private final Logger logger;

    @Autowired
    public ListingServiceImpl(ListingRepository dao, ListingMapper mapping,
                              ListingStatusHistoryRepository listingStatusHistoryRepository,
                              ListingStatsRepository listingStatsRepository,
                              UserRepository userRepository,
                              BuildingRepository buildingRepository,
                              Logger logger) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingStatusHistoryRepository = listingStatusHistoryRepository;
        this.listingStatsRepository = listingStatsRepository;
        this.userRepository = userRepository;
        this.buildingRepository = buildingRepository;
        this.logger = logger;
    }

    @Override
    @Transactional
    public ListingDto create(CreateListingDto dto) {
        validate(dto);

        User seller = userRepository.findById(dto.getSellerId())
                .orElseThrow(() -> {
                    logger.warn("Seller not found for listing creation: userId={}", dto.getSellerId());
                    return new NoSuchElementException("Seller not found");
                });
        Building building = buildingRepository.findById(dto.getBuildingId())
                .orElseThrow(() -> {
                    logger.warn("Building not found for listing creation: buildingId={}", dto.getBuildingId());
                    return new NoSuchElementException("Building not found");
                });

        Listing entity = mapping.toEntity(dto);
        entity.setSeller(seller);
        entity.setBuilding(building);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setStatus(ListingStatusType.DRAFT);
        Listing saved = dao.save(entity);
        logger.info("Listing created: listingId={}, sellerId={}, buildingId={}",
                saved.getListingId(), seller.getUserId(), building.getBuildingId());

        ListingStats entityStats = new ListingStats();
        entityStats.setListing(entity);
        entityStats.setImpressions(0L);
        entityStats.setViews(0L);
        entityStats.setUpdatedAt(LocalDateTime.now());

        listingStatsRepository.save(entityStats);

        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public ListingDto getListing(Long id) {
        Listing listing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Listing not found: id={}", id);
                    return new NoSuchElementException("Listing not found: id=" + id);
                });
        listingStatsRepository.incrementViews(id);
        return mapping.toDto(listing);
    }

    @Override
    @Transactional
    public List<ListingDto> getAllListings() {
        List<ListingDto> listings = dao.findAll().stream().map(mapping::toDto).toList();
        listingStatsRepository.incrementImpressions(
                listings.stream().map(ListingDto::getListingId).toList());
        logger.debug("Fetched {} listings", listings.size());
        return listings;
    }

    @Override
    @Transactional
    public ListingDto update(Long id, UpdateListingDto dto) {
        Listing existing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Listing not found for update: id={}", id);
                    return new NoSuchElementException("Listing not found: id=" + id);
                });
        mapping.updateEntityFromDto(dto, existing);
        ListingDto result = mapping.toDto(dao.save(existing));
        logger.info("Listing updated: id={}", id);
        return result;
    }

    @Override
    @Transactional
    public void deleteListing(Long id) {
        if (dao.findById(id).isEmpty()) {
            logger.warn("Listing not found for deletion: id={}", id);
            throw new NoSuchElementException("Listing not found: id=" + id);
        }
        dao.deleteById(id);
        logger.info("Listing deleted: id={}", id);
    }

    @Override
    @Transactional
    public ListingDto changeStatus(Long id, ListingStatusType newStatus, Long performedBy) {
        Objects.requireNonNull(newStatus, "status must not be null");
        Listing existing = dao.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Listing not found for status change: id={}", id);
                    return new NoSuchElementException("Listing not found: id=" + id);
                });

        ListingStatusType oldStatus = existing.getStatus();

        if (newStatus == oldStatus) {
            logger.info("Listing status unchanged: id={}, status={}", id, newStatus);
            return mapping.toDto(existing);
        }

        User performedByUser = userRepository.findById(performedBy)
                .orElseThrow(() -> {
                    logger.warn("User not found for status change: userId={}", performedBy);
                    return new NoSuchElementException("User not found: id=" + performedBy);
                });

        boolean isChangeStatus = false;

        if (performedByUser.getRole() == RoleType.USER) {
            if (oldStatus == ListingStatusType.DRAFT && newStatus == ListingStatusType.MODERATION) {
                logger.info("Listing submitted for moderation: id={}, user={}", id, performedByUser.getLogin());
                isChangeStatus = true;
            } else if (oldStatus == ListingStatusType.ACTIVE && newStatus == ListingStatusType.HIDDEN) {
                logger.info("Listing hidden by user: id={}, user={}", id, performedByUser.getLogin());
                isChangeStatus = true;
            } else if (oldStatus == ListingStatusType.HIDDEN && newStatus == ListingStatusType.ACTIVE) {
                logger.info("Listing restored to active by user: id={}, user={}", id, performedByUser.getLogin());
                isChangeStatus = true;
            } else {
                logger.warn("Status change not permitted for user: id={}, user={}, from={}, to={}",
                        id, performedByUser.getEmail(), oldStatus, newStatus);
            }
        }

        if (performedByUser.getRole() == RoleType.ADMIN || performedByUser.getRole() == RoleType.MODERATOR) {
            if (oldStatus == ListingStatusType.MODERATION && newStatus == ListingStatusType.ACTIVE) {
                logger.info("Listing approved: id={}, moderator={}", id, performedByUser.getLogin());
                isChangeStatus = true;
            } else if (newStatus == ListingStatusType.BLOCKED) {
                logger.info("Listing blocked: id={}, moderator={}", id, performedByUser.getLogin());
                isChangeStatus = true;
            } else if (oldStatus == ListingStatusType.BLOCKED && newStatus == ListingStatusType.HIDDEN) {
                logger.info("Listing unblocked: id={}, moderator={}", id, performedByUser.getLogin());
                isChangeStatus = true;
            } else {
                logger.warn("Status change not permitted for moderator/admin: id={}, user={}, from={}, to={}",
                        id, performedByUser.getEmail(), oldStatus, newStatus);
            }
        }

        if (isChangeStatus) {
            existing.setStatus(newStatus);
            Listing saved = dao.save(existing);

            ListingStatusHistory history = new ListingStatusHistory();
            history.setListing(existing);
            history.setOldStatus(oldStatus);
            history.setNewStatus(newStatus);
            history.setUpdatedBy(performedByUser);
            history.setUpdatedAt(LocalDateTime.now());
            history.setDescription("Status changed via changeStatus");

            listingStatusHistoryRepository.save(history);

            logger.info("Listing status changed: id={}, oldStatus={}, newStatus={}, performedBy={}",
                    id, oldStatus, newStatus, performedBy);
            return mapping.toDto(saved);
        } else {
            throw new AccessDeniedException("User is not allowed to change status from " + oldStatus + " to " + newStatus);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ListingDto getListingWithBuilding(Long id) {
        return dao.findByIdWithBuilding(id)
                .map(mapping::toDto)
                .orElseThrow(() -> {
                    logger.warn("Listing not found with building: id={}", id);
                    return new NoSuchElementException("Listing not found: id=" + id);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingDto> getListingsByPriceRange(BigDecimal min, BigDecimal max) {
        List<ListingDto> listings = dao.findByPriceBetween(min, max).stream()
                .map(mapping::toDto)
                .toList();
        logger.debug("Fetched {} listings in price range: min={}, max={}", listings.size(), min, max);
        return listings;
    }

    private void validate(CreateListingDto dto) {
        if (dto.getPrice() != null && dto.getPrice().signum() < 0) {
            logger.warn("Listing validation failed: price must be >= 0");
            throw new IllegalArgumentException("price must be >= 0");
        }
        if (dto.getTotalArea() != null && dto.getTotalArea().signum() <= 0) {
            logger.warn("Listing validation failed: totalArea must be > 0");
            throw new IllegalArgumentException("totalArea must be > 0");
        }
        if (dto.getLivingArea() != null && dto.getLivingArea().signum() <= 0) {
            logger.warn("Listing validation failed: livingArea must be > 0");
            throw new IllegalArgumentException("livingArea must be > 0");
        }
        if (dto.getKitchenArea() != null && dto.getKitchenArea().signum() <= 0) {
            logger.warn("Listing validation failed: kitchenArea must be > 0");
            throw new IllegalArgumentException("kitchenArea must be > 0");
        }
        if (dto.getFloor() != null && dto.getFloor() <= 0) {
            logger.warn("Listing validation failed: floor must be > 0");
            throw new IllegalArgumentException("floor must be > 0");
        }
        if (dto.getNumberOfRooms() != null && dto.getNumberOfRooms() < 0) {
            logger.warn("Listing validation failed: numberOfRooms must be >= 0");
            throw new IllegalArgumentException("numberOfRooms must be >= 0");
        }
    }
}