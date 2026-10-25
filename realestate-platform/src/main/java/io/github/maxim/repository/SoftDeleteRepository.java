package io.github.maxim.repository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface SoftDeleteRepository {

    int softDeleteUser(Long userId, LocalDateTime at);
    int softDeleteListingsBySeller(Long sellerId, LocalDateTime at);
    int softDeleteListing(Long listingId, LocalDateTime at);

    Optional<LocalDateTime> findUserDeletedAt(Long userId);
    Optional<DeletedListing> findDeletedListing(Long listingId);

    int restoreUser(Long userId, LocalDateTime deletedAt);
    int restoreListingsBySeller(Long sellerId, LocalDateTime deletedAt);
    int restoreListing(Long listingId);

    int purgeUsersDeletedBefore(LocalDateTime cutoff);
    int purgeListingsDeletedBefore(LocalDateTime cutoff);

    record DeletedListing(Long sellerId, LocalDateTime deletedAt) {}
}