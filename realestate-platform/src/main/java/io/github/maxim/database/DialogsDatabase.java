package io.github.maxim.database;

import io.github.maxim.entity.Dialogs;

import java.util.List;
import java.util.Optional;

public interface DialogsDatabase {
    Dialogs save(Dialogs entity);
    Optional<Dialogs> findById(Long id);
    List<Dialogs> findAll();
    Optional<Dialogs> findByListingIdAndBuyerId(Long listingId, Long buyerId);
    void deleteById(Long id);
}