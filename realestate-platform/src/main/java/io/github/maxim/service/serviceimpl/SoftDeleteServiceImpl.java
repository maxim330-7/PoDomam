package io.github.maxim.service.serviceimpl;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.enums.UserEventType;
import io.github.maxim.repository.SoftDeleteRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.SoftDeleteService;
import io.github.maxim.service.UserModerationLogService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.NoSuchElementException;

@Service
public class SoftDeleteServiceImpl implements SoftDeleteService {

    private final SoftDeleteRepository repo;
    private final UserRepository userRepository;
    private final Logger logger;
    private final int retentionDays;
    private final UserModerationLogService moderationLogService;

    @Autowired
    public SoftDeleteServiceImpl(SoftDeleteRepository repo,
                                 UserRepository userRepository,
                                 Logger logger,
                                 UserModerationLogService moderationLogService,
                                 @Value("${retention.days:30}") int retentionDays) {
        this.repo = repo;
        this.userRepository = userRepository;
        this.logger = logger;
        this.retentionDays = retentionDays;
        this.moderationLogService = moderationLogService;
    }

    @Override
    @Transactional
    public void deleteUser(Long userId, Long performedById) {
        LocalDateTime at = now();
        if (repo.softDeleteUser(userId, at) == 0) {
            throw new NoSuchElementException("User not found: id=" + userId);
        }

        UserModerationLogDto logDto = new UserModerationLogDto();
        logDto.setTargetUser(userId);
        logDto.setPerformedBy(performedById);
        logDto.setEventType(UserEventType.DELETED);
        logDto.setDescription("User deleted by administrator");
        moderationLogService.create(logDto);

        int listings = repo.hideActiveListingsBySeller(userId);
        logger.info("User soft-deleted: id={}, hiddenActiveListings={}", userId, listings);
    }

    @Override
    @Transactional
    public void deleteListing(Long listingId) {
        if (repo.softDeleteListing(listingId, now()) == 0) {
            throw new NoSuchElementException("Listing not found: id=" + listingId);
        }
        logger.info("Listing soft-deleted: id={}", listingId);
    }

    @Override
    @Transactional
    public void hideActiveListingsBySeller(Long sellerId) {
        int listings = repo.hideActiveListingsBySeller(sellerId);
        logger.info("Active listings hidden for seller: sellerId={}, count={}", sellerId, listings);
    }

    @Override
    @Transactional
    public void restoreUser(Long userId, Long performedById) {
        LocalDateTime deletedAt = repo.findUserDeletedAt(userId)
                .orElseThrow(() -> new NoSuchElementException("Deleted user not found: id=" + userId));
        ensureRestorable(deletedAt);

        UserModerationLogDto logDto = new UserModerationLogDto();
        logDto.setTargetUser(userId);
        logDto.setPerformedBy(performedById);
        logDto.setEventType(UserEventType.RESTORED);
        logDto.setDescription("User restored by administrator");
        moderationLogService.create(logDto);

        if (repo.restoreUser(userId, deletedAt) == 0) {
            throw new NoSuchElementException("Deleted user could not be restored: id=" + userId);
        }
        logger.info("User restored: id={}; listings remain hidden", userId);
    }

    @Override
    @Transactional
    public void restoreListing(Long listingId, String actorEmail) {
        SoftDeleteRepository.DeletedListing info = repo.findDeletedListing(listingId)
                .orElseThrow(() -> new NoSuchElementException("Deleted listing not found: id=" + listingId));
        User actor = userRepository.findByEmail(actorEmail)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        boolean isAdmin = actor.getRole() == RoleType.ADMIN;
        boolean isOwner = actor.getUserId().equals(info.sellerId());
        if (!isAdmin && (!isOwner || actor.isBlocked() || actor.getDeletedAt() != null)) {
            throw new AccessDeniedException("Not allowed to restore this listing");
        }
        ensureRestorable(info.deletedAt());

        if (repo.restoreListing(listingId) == 0) {
            throw new IllegalArgumentException("Seller account is deleted, restore the account first");
        }
        logger.info("Listing restored: id={}, by={}", listingId, actor.getUserId());
    }

    @Override
    @Transactional
    public void purgeExpired() {
        LocalDateTime cutoff = cutoff();
        int users = repo.purgeUsersDeletedBefore(cutoff);
        int listings = repo.purgeListingsDeletedBefore(cutoff);
        logger.info("Purge finished: users={}, listings={}, cutoff={}", users, listings, cutoff);
    }

    private void ensureRestorable(LocalDateTime deletedAt) {
        if (deletedAt == null || deletedAt.isBefore(cutoff())) {
            throw new NoSuchElementException("Retention period expired, restore is not possible");
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    private LocalDateTime cutoff() {
        return now().minusDays(retentionDays);
    }
}
