package io.github.maxim.service.serviceimpl;

import io.github.maxim.Transaction;
import io.github.maxim.database.ListingsDatabase;
import io.github.maxim.dto.CreateListingsDto;
import io.github.maxim.dto.ListingsDto;
import io.github.maxim.dto.UpdateListingsDto;
import io.github.maxim.dto.mapping.ListingsMapping;
import io.github.maxim.entity.Listings;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.service.ListingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

@Component
public class ListingsServiceImpl implements ListingsService {

    private final ListingsDatabase dao;
    private final ListingsMapping mapping;

    @Autowired
    public ListingsServiceImpl(ListingsDatabase dao, ListingsMapping mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public ListingsDto create(CreateListingsDto dto) {
        validate(dto);
        Listings entity = mapping.toEntity(dto);
        Listings saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public Optional<ListingsDto> getListing(Long id) {
        return dao.findById(id).map(mapping::toDto);
    }

    @Override
    @Transaction
    public List<ListingsDto> getAllListings() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public ListingsDto update(Long id, UpdateListingsDto dto) {
        Listings existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteListing(Long id) {
        dao.deleteById(id);
    }

    @Override
    public ListingsDto changeStatus(Long id, ListingStatusType status) {
        Objects.requireNonNull(status, "status must not be null");
        Listings existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
        existing.setStatus(status);
        return mapping.toDto(dao.save(existing));
    }

    private void validate(CreateListingsDto dto) {
        if (dto.getPrice() != null && dto.getPrice().signum() < 0) {
            throw new IllegalArgumentException("price must be >= 0");
        }
        if (dto.getTotalArea() != null && dto.getTotalArea().signum() <= 0) {
            throw new IllegalArgumentException("totalArea must be > 0");
        }
        if (dto.getLivingArea() != null && dto.getLivingArea().signum() <= 0) {
            throw new IllegalArgumentException("livingArea must be > 0");
        }
        if (dto.getKitchenArea() != null && dto.getKitchenArea().signum() <= 0) {
            throw new IllegalArgumentException("kitchenArea must be > 0");
        }
        if (dto.getFloor() != null && dto.getFloor() <= 0) {
            throw new IllegalArgumentException("floor must be > 0");
        }
        if (dto.getNumberOfRooms() != null && dto.getNumberOfRooms() < 0) {
            throw new IllegalArgumentException("numberOfRooms must be >= 0");
        }
    }
}