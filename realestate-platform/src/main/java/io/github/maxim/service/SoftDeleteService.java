package io.github.maxim.service;

public interface SoftDeleteService {
    void deleteUser(Long userId);
    void deleteListing(Long listingId);
    void restoreUser(Long userId);
    void restoreListing(Long listingId, String actorEmail);
    void purgeExpired();
}