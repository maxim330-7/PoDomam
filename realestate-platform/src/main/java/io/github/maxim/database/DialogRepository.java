package io.github.maxim.database;

import io.github.maxim.entity.Dialog;

import java.util.List;
import java.util.Optional;

public interface DialogRepository {
    Dialog save(Dialog entity);
    Optional<Dialog> findById(Long id);
    List<Dialog> findAll();
    Optional<Dialog> findByListingIdAndBuyerId(Long listingId, Long buyerId);
    void deleteById(Long id);
}