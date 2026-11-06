package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.Dialog;

import java.util.List;
import java.util.Optional;

public interface DialogRepository {
    List<Dialog> findAccessibleByUserId(UUID id, int offset, int size);
    long countAccessibleByUserId(UUID id);
    Optional<Dialog> findByListingIdAndBuyerId(UUID listingId, UUID buyerId);
    Optional<Dialog> findSupportDialogByBuyerId(UUID buyerId);
    List<Dialog> findAllSupportDialogs(int offset, int size);
    long countAllSupportDialogs();
    long countByListingId(UUID listingId);
}
