package io.github.maxim.repository;

import io.github.maxim.entity.Dialog;

import java.util.List;
import java.util.Optional;

public interface DialogRepository {
    Dialog save(Dialog entity);
    Optional<Dialog> findById(Long id);
    List<Dialog> findAccessibleByUserId(Long id);
    Optional<Dialog> findByListingIdAndBuyerId(Long listingId, Long buyerId);
    Optional<Dialog> findSupportDialogByBuyerId(Long buyerId);
    void deleteById(Long id);
    List<Dialog> findAllSupportDialogs();
    long countByListingId(Long listingId);
}
