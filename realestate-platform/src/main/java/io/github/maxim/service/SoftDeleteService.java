package io.github.maxim.service;

public interface SoftDeleteService {
    void deleteUser(Long userId, Long performedById);
    void deleteListing(Long listingId);
    void hideActiveListingsBySeller(Long sellerId);
    void restoreUser(Long userId, Long performedById);
    void restoreListing(Long listingId, String actorEmail);
    void purgeExpired();
}
