package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.Listing;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ListingRepository {

    Listing save(Listing entity);
    void deleteById(UUID id);
    void softDeleteById(UUID id);

    Optional<Listing> findById(UUID id);

    List<Listing> findAll();

    List<Listing> findBySellerId(UUID sellerId);
    List<Listing> findBySellerId(UUID sellerId, int offset, int size);
    long countBySellerId(UUID sellerId);
    int hideActiveBySeller(UUID sellerId);

    List<Listing> findPublicListings();
    List<Listing> findPublicListings(int offset, int size);
    long countPublicListings();

    List<Listing> findByPriceBetween(
            BigDecimal minPrice,
            BigDecimal maxPrice
    );
    List<Listing> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, int offset, int size);
    long countByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    List<Listing> findPublicByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    List<Listing> findPublicByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, int offset, int size);
    long countPublicByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    List<Listing> findAll(int offset, int size);
    long countAll();

    Optional<Listing> findByIdWithBuilding(UUID id);
    Optional<Listing> findByIdWithBuildingJpql(UUID id);
    Optional<Listing> findByIdWithBuildingGraph(UUID id);
}
