package io.github.maxim.database;

import io.github.maxim.entity.ListingStatusHistory;

import java.util.List;
import java.util.Optional;

public interface ListingStatusHistoryRepository {
    ListingStatusHistory save(ListingStatusHistory entity);
    Optional<ListingStatusHistory> findById(Long id);
    List<ListingStatusHistory> findAll();
    void deleteById(Long id);
}