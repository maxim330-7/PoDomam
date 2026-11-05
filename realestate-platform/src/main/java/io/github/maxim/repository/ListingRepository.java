package io.github.maxim.repository;

import io.github.maxim.entity.Listing;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ListingRepository {

    Listing save(Listing entity);
    void deleteById(Long id);

    Optional<Listing> findById(Long id);

    List<Listing> findAll();

    List<Listing> findBySellerId(Long sellerId);
    int hideActiveBySeller(Long sellerId);

    List<Listing> findPublicListings();

    List<Listing> findByPriceBetween(
            BigDecimal minPrice,
            BigDecimal maxPrice
    );

    List<Listing> findPublicByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    Optional<Listing> findByIdWithBuilding(Long id);
    Optional<Listing> findByIdWithBuildingJpql(Long id);
    Optional<Listing> findByIdWithBuildingGraph(Long id);
}
