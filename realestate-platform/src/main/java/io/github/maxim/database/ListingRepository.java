package io.github.maxim.database;

import io.github.maxim.entity.Listing;

import java.util.List;
import java.util.Optional;

public interface ListingRepository {

    Listing save(Listing entity);

    Optional<Listing> findById(Long id);

    List<Listing> findAll();

    void deleteById(Long id);
}
