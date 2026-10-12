package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.ListingRepository;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.dto.mapper.ListingMapper;
import io.github.maxim.entity.Listing;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.service.ListingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class ListingServiceImpl implements ListingService {

    private final ListingRepository dao;
    private final ListingMapper mapping;

    @Autowired
    public ListingServiceImpl(ListingRepository dao, ListingMapper mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public ListingDto create(CreateListingDto dto) {
        validate(dto);
        Listing entity = mapping.toEntity(dto);
        Listing saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public ListingDto getListing(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
    }

    @Override
    public List<ListingDto> getAllListings() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public ListingDto update(Long id, UpdateListingDto dto) {
        Listing existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    public void deleteListing(Long id) {
        dao.deleteById(id);
    }

    @Override
    public ListingDto changeStatus(Long id, ListingStatusType status) {
        Objects.requireNonNull(status, "status must not be null");
        Listing existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
        existing.setStatus(status);
        return mapping.toDto(dao.save(existing));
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