package io.github.maxim.service;

import java.util.UUID;

public interface SoftDeleteService {
    void deleteUser(UUID userId, UUID performedById);
    void deleteListing(UUID listingId);
    void hideActiveListingsBySeller(UUID sellerId);
    void restoreUser(UUID userId, UUID performedById);
    void restoreListing(UUID listingId, String actorEmail);
    void purgeExpired();
}
