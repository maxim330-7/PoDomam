package io.github.maxim.service.serviceimpl;

import io.github.maxim.Transaction;
import io.github.maxim.database.ListingStatusHistoryDatabase;
import io.github.maxim.database.ListingsDatabase;
import io.github.maxim.dto.CreateListingsDto;
import io.github.maxim.dto.ListingsDto;
import io.github.maxim.dto.UpdateListingsDto;
import io.github.maxim.dto.mapping.ListingsMapping;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.Listings;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.service.ListingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

@Component
public class ListingsServiceImpl implements ListingsService {

    private final ListingsDatabase dao;
    private final ListingsMapping mapping;
    private final ListingStatusHistoryDatabase listingStatusHistoryDao;

    @Autowired
    public ListingsServiceImpl(ListingsDatabase dao,
                               ListingsMapping mapping,
                               ListingStatusHistoryDatabase listingStatusHistoryDao) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingStatusHistoryDao = listingStatusHistoryDao;
    }

    @Override
    @Transaction
    public ListingsDto create(CreateListingsDto dto) {
        validate(dto);
        Listings entity = mapping.toEntity(dto);
        Listings saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transaction
    public Optional<ListingsDto> getListing(Long id) {
        return dao.findById(id).map(mapping::toDto);
    }

    @Override
    @Transaction
    public List<ListingsDto> getAllListings() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transaction
    public ListingsDto update(Long id, UpdateListingsDto dto) {
        Listings existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transaction
    public void deleteListing(Long id) {
        dao.deleteById(id);
    }

    @Override
    @Transaction
    public ListingsDto changeStatus(Long id, ListingStatusType newStatus, Long performedBy) {
        Objects.requireNonNull(newStatus, "status must not be null");
        Listings existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));

        ListingStatusType oldStatus = existing.getStatus();

        if (newStatus == oldStatus){
            return mapping.toDto(existing);
        }

        existing.setStatus(newStatus);
        Listings saved = dao.save(existing);

        ListingStatusHistory history = ListingStatusHistory.builder()
                .listingId(id)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .updatedBy(performedBy)
                .updatedAt(LocalDateTime.now())
                .description("Status changed via changeStatus")
                .build();

        listingStatusHistoryDao.save(history);

        return mapping.toDto(saved);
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