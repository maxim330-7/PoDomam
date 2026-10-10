package io.github.maxim.service.serviceimpl;

import io.github.maxim.Transaction;
import io.github.maxim.database.ListingRepository;
import io.github.maxim.database.dao.ListingStatusHistoryRepositoryJDBCImpl;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.dto.mapper.ListingMapper;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.service.ListingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class ListingServiceImpl implements ListingService {

    private final ListingRepository dao;
    private final ListingMapper mapping;
    private final ListingStatusHistoryRepositoryJDBCImpl listingStatusHistoryRepositoryJDBCImpl;

    @Autowired
    public ListingServiceImpl(ListingRepository dao, ListingMapper mapping,
                              ListingStatusHistoryRepositoryJDBCImpl listingStatusHistoryRepositoryJDBCImpl) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingStatusHistoryRepositoryJDBCImpl = listingStatusHistoryRepositoryJDBCImpl;
    }

    @Override
    @Transaction
    public ListingDto create(CreateListingDto dto) {
        validate(dto);
        Listing entity = mapping.toEntity(dto);
        Listing saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transaction
    public ListingDto getListing(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
    }

    @Override
    @Transaction
    public List<ListingDto> getAllListings() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transaction
    public ListingDto update(Long id, UpdateListingDto dto) {
        Listing existing = dao.findById(id)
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
    public ListingDto changeStatus(Long id, ListingStatusType newStatus, Long performedBy) {
        Objects.requireNonNull(newStatus, "status must not be null");
        Listing existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));

        ListingStatusType oldStatus = existing.getStatus();

        if (newStatus == oldStatus){
            return mapping.toDto(existing);
        }

        existing.setStatus(newStatus);
        Listing saved = dao.save(existing);

        ListingStatusHistory history = new ListingStatusHistory();
        history.setListingId(id);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setUpdatedBy(performedBy);
        history.setUpdatedAt(LocalDateTime.now());
        history.setDescription("Status changed via changeStatus");

        listingStatusHistoryRepositoryJDBCImpl.save(history);

        return mapping.toDto(saved);
    }

    private void validate(CreateListingDto dto) {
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