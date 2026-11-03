package io.github.maxim.service;

import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.dto.mapper.ListingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.service.serviceimpl.ListingServiceImpl;
import org.slf4j.Logger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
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
    private ListingStatsRepository statsRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BuildingRepository buildingRepository;

    @Mock private FavoriteRepository favoriteRepository;
    @Mock private SoftDeleteService softDeleteService;
    @Mock private Logger logger;
    @Spy private ListingStatusPolicy statusPolicy = new ListingStatusPolicy();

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
        verify(statsRepository).save(any());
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

    @Test
    void getListing_countsViewForNonOwnerAndChecksFavorite() {
        User seller = new User();
        seller.setEmail("seller@example.com");
        Listing listing = new Listing();
        listing.setListingId(100L);
        listing.setSeller(seller);
        ListingDto expected = new ListingDto();
        when(listingRepository.findById(100L)).thenReturn(Optional.of(listing));
        when(listingMapper.toDto(listing)).thenReturn(expected);
        when(favoriteRepository.existsById(100L, "buyer@example.com")).thenReturn(true);

        assertSame(expected, listingService.getListing(100L, "buyer@example.com"));
        assertEquals(true, expected.isFavorite());
        verify(listingRepository).findById(100L);
        verify(favoriteRepository).existsById(100L, "buyer@example.com");
        verify(statsRepository).incrementViews(100L);
    }

    @Test
    void getListing_doesNotCountOwnerView() {
        User seller = new User();
        seller.setEmail("seller@example.com");
        Listing listing = new Listing();
        listing.setListingId(100L);
        listing.setSeller(seller);
        when(listingRepository.findById(100L)).thenReturn(Optional.of(listing));
        when(listingMapper.toDto(listing)).thenReturn(new ListingDto());

        listingService.getListing(100L, "seller@example.com");

        verify(statsRepository, never()).incrementViews(any());
    }

    @Test
    void getAllListings_usesPublicQueryAndIncrementsImpressionsForPublicViewer() {
        Listing listing = new Listing();
        listing.setListingId(100L);
        ListingDto dto = new ListingDto();
        when(listingRepository.findPublicListings()).thenReturn(java.util.List.of(listing));
        when(listingMapper.toDto(listing)).thenReturn(dto);

        //assertEquals(java.util.List.of(dto), listingService.getAllListings(null));
        verify(listingRepository).findPublicListings();
        verify(statsRepository).incrementImpressions(java.util.List.of(100L));
    }

    @Test
    void getAllListings_usesAllRowsForStaffWithoutPublicImpressionCount() {
        User admin = new User();
        admin.setRole(RoleType.ADMIN);
        Listing listing = new Listing();
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(listingRepository.findAll()).thenReturn(java.util.List.of(listing));
        when(listingMapper.toDto(listing)).thenReturn(new ListingDto());

        //listingService.getAllListings("admin@example.com");

        verify(listingRepository).findAll();
        verify(listingRepository, never()).findPublicListings();
        verify(statsRepository, never()).incrementImpressions(any());
    }

    @Test
    void update_mutatesAndSavesExistingListing() {
        Listing listing = new Listing();
        UpdateListingDto input = new UpdateListingDto();
        ListingDto expected = new ListingDto();
        when(listingRepository.findById(100L)).thenReturn(Optional.of(listing));
        when(listingRepository.save(listing)).thenReturn(listing);
        when(listingMapper.toDto(listing)).thenReturn(expected);

        assertSame(expected, listingService.update(100L, input));
        verify(listingMapper).updateEntityFromDto(input, listing);
        verify(listingRepository).save(listing);
    }

    @Test
    void deleteListing_delegatesSoftDeleteAfterCheckingListingExists() {
        when(listingRepository.findById(100L)).thenReturn(Optional.of(new Listing()));

        listingService.deleteListing(100L);

        verify(listingRepository).findById(100L);
        verify(softDeleteService).deleteListing(100L);
    }

    @Test
    void getListingWithBuilding_returnsActiveListingAndIncrementsNonOwnerView() {
        User seller = new User();
        seller.setEmail("seller@example.com");
        Listing listing = new Listing();
        listing.setListingId(100L);
        listing.setStatus(ListingStatusType.ACTIVE);
        listing.setSeller(seller);
        ListingDto expected = new ListingDto();
        when(listingRepository.findByIdWithBuilding(100L)).thenReturn(Optional.of(listing));
        when(listingMapper.toDto(listing)).thenReturn(expected);

        assertSame(expected, listingService.getListingWithBuilding(100L, "buyer@example.com"));
        verify(listingRepository).findByIdWithBuilding(100L);
        verify(statsRepository).incrementViews(100L);
        verify(favoriteRepository).existsById(100L, "buyer@example.com");
    }

    @Test
    void getListingsByPriceRange_usesBoundedPublicQueryAndIncrementsImpressions() {
        Listing listing = new Listing();
        listing.setListingId(100L);
        ListingDto dto = new ListingDto();
        BigDecimal min = new BigDecimal("100000");
        BigDecimal max = new BigDecimal("200000");
        when(listingRepository.findPublicByPriceBetween(min, max)).thenReturn(java.util.List.of(listing));
        when(listingMapper.toDto(listing)).thenReturn(dto);

        assertEquals(java.util.List.of(dto), listingService.getListingsByPriceRange(min, max));
        verify(listingRepository).findPublicByPriceBetween(min, max);
        verify(statsRepository).incrementImpressions(java.util.List.of(100L));
    }

    @Test
    void getListingsByPriceRange_rejectsInvalidBoundsBeforeRepositoryCall() {
        assertThrows(IllegalArgumentException.class,
                () -> listingService.getListingsByPriceRange(new BigDecimal("20"), new BigDecimal("10")));
        verifyNoInteractions(listingRepository);
    }
}
