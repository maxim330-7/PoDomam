package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.dto.mapper.ListingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.service.ListingService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class ListingServiceImpl implements ListingService {

    private final ListingRepository dao;
    private final ListingMapper mapping;
    private final ListingStatusHistoryRepository listingStatusHistoryRepository;
    private final UserRepository userRepository;
    private final BuildingRepository buildingRepository;

    @Autowired
    public ListingServiceImpl(ListingRepository dao, ListingMapper mapping,
                              ListingStatusHistoryRepository listingStatusHistoryRepository,
                              UserRepository userRepository,
                              BuildingRepository buildingRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.listingStatusHistoryRepository = listingStatusHistoryRepository;
        this.userRepository = userRepository;
        this.buildingRepository = buildingRepository;
    }

    @Override
    @Transactional
    public ListingDto create(CreateListingDto dto) {
        validate(dto);

        User seller = userRepository.findById(dto.getSellerId())
                .orElseThrow(() -> new NoSuchElementException("Seller not found"));
        Building building = buildingRepository.findById(dto.getBuildingId())
                .orElseThrow(() -> new NoSuchElementException("Building not found"));

        Listing entity = mapping.toEntity(dto);
        entity.setSeller(seller);
        entity.setBuilding(building);
        entity.setCreatedAt(LocalDateTime.now());
        Listing saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public ListingDto getListing(Long id) {
        return dao.findById(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
    }

    @Override
    @Transactional
    public List<ListingDto> getAllListings() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public ListingDto update(Long id, UpdateListingDto dto) {
        Listing existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
        mapping.updateEntityFromDto(dto, existing);
        return mapping.toDto(dao.save(existing));
    }

    @Override
    @Transactional
    public void deleteListing(Long id) {
        dao.deleteById(id);
    }

    @Override
    @Transactional
    public ListingDto changeStatus(Long id, ListingStatusType newStatus, Long performedBy) {
        Objects.requireNonNull(newStatus, "status must not be null");
        Listing existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));

        ListingStatusType oldStatus = existing.getStatus();

        if (newStatus == oldStatus){
            return mapping.toDto(existing);
        }

        User performedByUser = userRepository.findById(performedBy)
                .orElseThrow(() -> new NoSuchElementException("User not found: id=" + performedBy));

        existing.setStatus(newStatus);
        Listing saved = dao.save(existing);

        ListingStatusHistory history = new ListingStatusHistory();
        history.setListing(existing);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setUpdatedBy(performedByUser);
        history.setUpdatedAt(LocalDateTime.now());
        history.setDescription("Status changed via changeStatus");

        listingStatusHistoryRepository.save(history);

        return mapping.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ListingDto getListingWithBuilding(Long id) {
        return dao.findByIdWithBuilding(id)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException("Listing not found: id=" + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingDto> getListingsByPriceRange(BigDecimal min, BigDecimal max) {
        return dao.findByPriceBetween(min, max).stream()
                .map(mapping::toDto)
                .toList();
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