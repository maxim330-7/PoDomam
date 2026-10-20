package io.github.maxim.service;

import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.mapper.ListingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import io.github.maxim.service.serviceimpl.ListingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingServiceImplTest {

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private ListingMapper listingMapper;

    @Mock
    private ListingStatusHistoryRepository historyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BuildingRepository buildingRepository;

    @InjectMocks
    private ListingServiceImpl listingService;

    @Test
    void create_shouldSaveListingWithSellerBuildingAndCreatedAt() {
        Long sellerId = 1L;
        Long buildingId = 2L;

        CreateListingDto dto = new CreateListingDto();
        dto.setSellerId(sellerId);
        dto.setBuildingId(buildingId);
        dto.setTitle("Квартира");
        dto.setPrice(new BigDecimal("50000"));
        dto.setTotalArea(new BigDecimal("50.00"));
        dto.setRenovation(RenovationType.NONE);
        dto.setPropertyType(PropertyType.APARTMENT);
        dto.setFloor(3);
        dto.setNumberOfRooms(1);

        User seller = new User();
        seller.setUserId(sellerId);
        seller.setLogin("seller");

        Building building = new Building();
        building.setBuildingId(buildingId);
        building.setStreet("Тверская");

        Listing mapped = new Listing();
        mapped.setTitle("Квартира");
        mapped.setPrice(new BigDecimal("50000"));
        mapped.setStatus(ListingStatusType.DRAFT);

        ListingDto expectedDto = new ListingDto();
        expectedDto.setListingId(100L);
        expectedDto.setTitle("Квартира");

        when(userRepository.findById(sellerId)).thenReturn(Optional.of(seller));
        when(buildingRepository.findById(buildingId)).thenReturn(Optional.of(building));
        when(listingMapper.toEntity(dto)).thenReturn(mapped);
        when(listingRepository.save(any(Listing.class))).thenAnswer(inv -> {
            Listing saved = inv.getArgument(0);
            saved.setListingId(100L);
            return saved;
        });
        when(listingMapper.toDto(any(Listing.class))).thenReturn(expectedDto);

        ListingDto result = listingService.create(dto);

        assertSame(expectedDto, result);
        assertEquals("Квартира", result.getTitle());

        verify(userRepository).findById(sellerId);
        verify(buildingRepository).findById(buildingId);

        ArgumentCaptor<Listing> captor = ArgumentCaptor.forClass(Listing.class);
        verify(listingRepository).save(captor.capture());
        Listing saved = captor.getValue();

        assertSame(seller, saved.getSeller(), "seller должен быть установлен");
        assertSame(building, saved.getBuilding(), "building должен быть установлен");
        assertNotNull(saved.getCreatedAt(), "createdAt должен быть установлен");
        assertEquals(ListingStatusType.DRAFT, saved.getStatus());

        verifyNoInteractions(historyRepository);
    }

    @Test
    void create_shouldThrow_whenSellerNotFound() {
        CreateListingDto dto = new CreateListingDto();
        dto.setSellerId(999L);
        dto.setBuildingId(1L);
        dto.setTotalArea(new BigDecimal("50.00"));

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class,
                () -> listingService.create(dto));

        verify(listingRepository, never()).save(any());
    }

    @Test
    void create_shouldThrow_whenBuildingNotFound() {
        CreateListingDto dto = new CreateListingDto();
        dto.setSellerId(1L);
        dto.setBuildingId(999L);
        dto.setTotalArea(new BigDecimal("50.00"));

        User seller = new User();
        seller.setUserId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(buildingRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class,
                () -> listingService.create(dto));

        verify(listingRepository, never()).save(any());
    }
}