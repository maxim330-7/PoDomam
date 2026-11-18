package io.github.maxim.service.serviceimpl;

import io.github.maxim.dto.mapper.BuildingMapper;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.ChangeListingStatusDto;
import io.github.maxim.dto.CreateListingDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.ListingFilterDto;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.dto.UpdateListingDto;
import io.github.maxim.dto.mapper.ListingMapper;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.ListingStatusPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
//Класс тестов: проверяет объявлений.
class ListingServiceImplTest {
    private static final String OWNER_EMAIL = "seller@example.com";
    private static final String ADMIN_EMAIL = "admin@example.com";
    private static final UUID OWNER_ID = UUID.fromString("00000000-0000-0000-0000-000000000071");
    private static final UUID ADMIN_ID = UUID.fromString("00000000-0000-0000-0000-000000000070");
    private static final UUID OTHER_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000072");
    private static final UUID BUILDING_ID = UUID.fromString("00000000-0000-0000-0000-000000000073");
    private static final UUID LISTING_ID = UUID.fromString("00000000-0000-0000-0000-000000000074");

    @Mock private ListingRepository listingRepository;
    @Mock private GenericDao<Listing, UUID> listingDao;
    @Mock private GenericDao<User, UUID> userDao;
    @Mock private GenericDao<Building, UUID> buildingDao;
    @Mock private GenericDao<ListingStats, UUID> statsDao;
    @Mock private GenericDao<ListingStatusHistory, UUID> historyDao;
    @Mock private ListingMapper mapper;
    @Mock private ListingStatsRepository listingStatsRepository;
    @Mock private ListingStatusPolicy statusPolicy;
    @Mock private UserRepository userRepository;
    @Mock private Logger logger;
    @Mock private FavoriteRepository favoriteRepository;
    @Mock private BuildingMapper buildingMapper;

    private ListingServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ListingServiceImpl(
                listingRepository,
                listingDao,
                userDao,
                buildingDao,
                statsDao,
                historyDao,
                mapper,
                listingStatsRepository,
                statusPolicy,
                userRepository,
                logger,
                favoriteRepository,
                buildingMapper
        );
    }

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldSaveDraftAndInitializeStats_whenSellerAndBuildingExist() {
        // Arrange
        CreateListingDto input = createListingRequest();
        User seller = user(OWNER_ID, RoleType.USER, OWNER_EMAIL);
        Building building = new Building();
        Listing listing = new Listing();
        listing.setListingId(LISTING_ID);
        ListingDto expected = new ListingDto();

        when(userDao.find(OWNER_ID)).thenReturn(seller);
        when(buildingDao.find(BUILDING_ID)).thenReturn(building);
        when(listingRepository.existsByBuildingIdAndPropertyType(BUILDING_ID, PropertyType.HOUSE)).thenReturn(false);
        when(mapper.toEntity(input)).thenReturn(listing);
        when(listingDao.save(any(Listing.class))).thenReturn(listing);
        when(mapper.toDto(listing)).thenReturn(expected);

        // Act
        ListingDto result = service.create(input, OWNER_ID);

        // Assert
        assertEquals(new CreationOutcome(expected, ListingStatusType.DRAFT),
                new CreationOutcome(result, listing.getStatus()));
        verify(listingDao).save(any(Listing.class));
        verify(statsDao).save(any(ListingStats.class));
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenSellerDoesNotExist() {
        // Arrange
        when(userDao.find(OWNER_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(createListingRequest(), OWNER_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(buildingDao, never()).find(any());
        verify(listingDao, never()).save(any());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenBuildingDoesNotExist() {
        // Arrange
        when(userDao.find(OWNER_ID)).thenReturn(user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        when(buildingDao.find(BUILDING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(createListingRequest(), OWNER_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(listingDao, never()).save(any());
    }

    //Проверяет: создание записи при конфликте или повторной записи.
    @Test
    void create_shouldThrowConflict_whenHouseListingAlreadyExists() {
        // Arrange
        CreateListingDto input = createListingRequest();
        input.setPropertyType(PropertyType.HOUSE);
        User seller = user(OWNER_ID, RoleType.USER, OWNER_EMAIL);
        Building building = new Building();
        building.setBuildingId(BUILDING_ID);
        when(userDao.find(OWNER_ID)).thenReturn(seller);
        when(buildingDao.find(BUILDING_ID)).thenReturn(building);
        when(listingRepository.existsByBuildingIdAndPropertyType(BUILDING_ID, PropertyType.HOUSE)).thenReturn(true);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input, OWNER_ID));

        // Assert
        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        verify(listingDao, never()).save(any());
    }

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldSetAddressDetailsToNull_whenPropertyTypeIsHouse() {
        // Arrange
        CreateListingDto input = createListingRequest();
        input.setPropertyType(PropertyType.HOUSE);
        input.setAddressDetails("кв. 5");
        User seller = user(OWNER_ID, RoleType.USER, OWNER_EMAIL);
        Building building = new Building();
        building.setBuildingId(BUILDING_ID);
        Listing listing = new Listing();
        listing.setAddressDetails("кв. 5");
        when(userDao.find(OWNER_ID)).thenReturn(seller);
        when(buildingDao.find(BUILDING_ID)).thenReturn(building);
        when(listingRepository.existsByBuildingIdAndPropertyType(BUILDING_ID, PropertyType.HOUSE)).thenReturn(false);
        when(mapper.toEntity(input)).thenReturn(listing);
        when(listingDao.save(any(Listing.class))).thenReturn(listing);

        // Act
        service.create(input, OWNER_ID);

        // Assert
        ArgumentCaptor<Listing> savedListing = ArgumentCaptor.forClass(Listing.class);
        verify(listingDao).save(savedListing.capture());
        assertEquals(null, savedListing.getValue().getAddressDetails());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getListing_shouldUseGenericDaoWithoutBuildingFetch_whenWithBuildingsIsFalse() {
        // Arrange
        Listing listing = listing(ListingStatusType.ACTIVE, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        ListingDto expected = new ListingDto();
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(mapper.toDto(listing)).thenReturn(expected);
        when(favoriteRepository.existsById(LISTING_ID, null)).thenReturn(false);

        // Act
        ListingDto result = service.getListing(LISTING_ID, null, false);

        // Assert
        assertSame(expected, result);
        verify(listingDao).find(LISTING_ID);
        verify(listingStatsRepository).incrementViews(LISTING_ID);
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getListing_shouldUseBuildingFetch_whenWithBuildingsIsTrue() {
        // Arrange
        Listing listing = listing(ListingStatusType.ACTIVE, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        ListingDto expected = new ListingDto();
        when(listingRepository.findByIdWithBuilding(LISTING_ID)).thenReturn(Optional.of(listing));
        when(mapper.toDto(listing)).thenReturn(expected);
        when(favoriteRepository.existsById(LISTING_ID, OWNER_EMAIL)).thenReturn(true);

        // Act
        ListingDto result = service.getListing(LISTING_ID, OWNER_EMAIL, true);

        // Assert
        assertSame(expected, result);
        verify(listingRepository).findByIdWithBuilding(LISTING_ID);
        verify(listingStatsRepository, never()).incrementViews(any());
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getListing_shouldThrowNotFound_whenListingDoesNotExist() {
        // Arrange
        when(listingDao.find(LISTING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getListing(LISTING_ID, null, false));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getListing_shouldThrowNotFound_whenBuildingFetchDoesNotFindListing() {
        // Arrange
        when(listingRepository.findByIdWithBuilding(LISTING_ID)).thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getListing(LISTING_ID, null, true));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllListings_shouldSearchPublicListingsAndCountImpressions_whenViewerIsNotStaff() {
        // Arrange
        Listing listing = listing(ListingStatusType.ACTIVE, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        ListingDto dto = new ListingDto();
        ListingFilterDto filter = new ListingFilterDto();
        when(listingRepository.search(filter, true, 20, 10)).thenReturn(List.of(listing));
        when(listingRepository.countSearch(filter, true)).thenReturn(1L);
        when(mapper.toDto(listing)).thenReturn(dto);

        // Act
        PageResponse<ListingDto> result = service.getAllListings(null, filter, 2, 10);

        // Assert
        assertEquals(List.of(dto), result.getContent());
        verify(listingRepository).search(filter, true, 20, 10);
        verify(listingStatsRepository).incrementImpressions(List.of(LISTING_ID));
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllListings_shouldSearchAllListingsWithoutImpressions_whenViewerIsAdmin() {
        // Arrange
        User admin = user(OTHER_USER_ID, RoleType.ADMIN, ADMIN_EMAIL);
        ListingFilterDto filter = new ListingFilterDto();
        when(userRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.of(admin));
        when(listingRepository.search(filter, false, 0, 20)).thenReturn(List.of());
        when(listingRepository.countSearch(filter, false)).thenReturn(0L);

        // Act
        PageResponse<ListingDto> result = service.getAllListings(ADMIN_EMAIL, filter, 0, 20);

        // Assert
        assertEquals(List.of(), result.getContent());
        verify(listingRepository).search(filter, false, 0, 20);
        verify(listingStatsRepository, never()).incrementImpressions(any());
    }

    //Проверяет: получение или поиск данных с некорректными данными отклоняется.
    @Test
    void getAllListings_shouldThrowBadRequest_whenMinimumPriceExceedsMaximum() {
        // Arrange
        ListingFilterDto filter = new ListingFilterDto();
        filter.setMinPrice(new BigDecimal("20000"));
        filter.setMaxPrice(new BigDecimal("10000"));

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.getAllListings(null, filter, 0, 20));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(listingRepository, never()).search(any(ListingFilterDto.class), anyBoolean(), any(Integer.class), any(Integer.class));
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getListingsByOwner_shouldReturnOwnerPage_whenListingsExist() {
        // Arrange
        Listing listing = listing(ListingStatusType.DRAFT, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        ListingDto dto = new ListingDto();
        when(listingRepository.findBySellerId(OWNER_ID, 20, 10)).thenReturn(List.of(listing));
        when(listingRepository.countBySellerId(OWNER_ID)).thenReturn(1L);
        when(mapper.toDto(listing)).thenReturn(dto);

        // Act
        PageResponse<ListingDto> result = service.getListingsByOwner(OWNER_ID, 2, 10);

        // Assert
        assertEquals(List.of(dto), result.getContent());
        verify(listingRepository).findBySellerId(OWNER_ID, 20, 10);
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldSaveMappedListing_whenListingExists() {
        // Arrange
        Listing listing = listing(ListingStatusType.DRAFT, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        UpdateListingDto input = new UpdateListingDto();
        ListingDto expected = new ListingDto();
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(listingDao.update(listing)).thenReturn(listing);
        when(mapper.toDto(listing)).thenReturn(expected);

        // Act
        ListingDto result = service.update(LISTING_ID, input);

        // Assert
        assertSame(expected, result);
        verify(mapper).updateEntityFromDto(input, listing);
        verify(listingDao).update(listing);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void update_shouldThrowNotFound_whenListingDoesNotExist() {
        // Arrange
        when(listingDao.find(LISTING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(LISTING_ID, new UpdateListingDto()));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(listingDao, never()).update(any());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteListing_shouldSetHiddenStatusAndSoftDelete_whenListingExists() {
        // Arrange
        Listing listing = listing(ListingStatusType.ACTIVE, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        User deleter = user(ADMIN_ID, RoleType.ADMIN, ADMIN_EMAIL);
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(userDao.find(ADMIN_ID)).thenReturn(deleter);
        when(listingDao.update(any(Listing.class))).thenReturn(listing);

        // Act
        service.deleteListing(LISTING_ID, ADMIN_ID);

        // Assert
        assertEquals(ListingStatusType.HIDDEN, listing.getStatus());
        verify(listingDao).update(listing);
        verify(listingDao, never()).delete(LISTING_ID);
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteListing_shouldSetDeletedAt_whenListingExists() {
        // Arrange
        Listing listing = listing(ListingStatusType.ACTIVE, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(listingDao.update(any(Listing.class))).thenReturn(listing);

        // Act
        service.deleteListing(LISTING_ID, null);

        // Assert
        assertNotNull(listing.getDeletedAt());
        verify(listingDao).update(listing);
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteListing_shouldRecordDeletingUser_whenActorExists() {
        // Arrange
        Listing listing = listing(ListingStatusType.ACTIVE, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        User deleter = user(ADMIN_ID, RoleType.ADMIN, ADMIN_EMAIL);
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(userDao.find(ADMIN_ID)).thenReturn(deleter);
        when(listingDao.update(any(Listing.class))).thenReturn(listing);

        // Act
        service.deleteListing(LISTING_ID, ADMIN_ID);

        // Assert
        assertSame(deleter, listing.getDeletedBy());
        verify(listingDao).update(listing);
    }

    //Проверяет: удаление записи при отсутствии записи, ожидается 404.
    @Test
    void deleteListing_shouldThrowNotFound_whenListingDoesNotExist() {
        // Arrange
        when(listingDao.find(LISTING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.deleteListing(LISTING_ID, ADMIN_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(listingDao, never()).update(any());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @ParameterizedTest
    @CsvSource(value = {
            "USER,true,DRAFT,MODERATION,NULL",
            "USER,true,ACTIVE,HIDDEN,NULL",
            "USER,true,HIDDEN,ACTIVE,NULL",
            "MODERATOR,false,MODERATION,ACTIVE,NULL",
            "MODERATOR,false,MODERATION,DRAFT,Review reason",
            "ADMIN,false,MODERATION,ACTIVE,NULL",
            "ADMIN,false,MODERATION,DRAFT,Review reason",
            "ADMIN,false,MODERATION,BLOCKED,Policy reason",
            "ADMIN,false,ACTIVE,BLOCKED,Policy reason",
            "ADMIN,false,HIDDEN,BLOCKED,Policy reason",
            "ADMIN,false,DRAFT,BLOCKED,Policy reason",
            "ADMIN,false,BLOCKED,MODERATION,NULL"
    }, nullValues = "NULL")
    void changeStatus_shouldPersistAllowedTransition_whenPolicyAllows(
            RoleType role, boolean owner, ListingStatusType from, ListingStatusType to, String comment) {
        // Arrange
        User actor = user(owner ? OWNER_ID : OTHER_USER_ID, role, owner ? OWNER_EMAIL : ADMIN_EMAIL);
        Listing listing = listing(from, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        ListingDto expected = new ListingDto();
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(userRepository.findByEmail(actor.getEmail())).thenReturn(Optional.of(actor));
        when(statusPolicy.isAllowed(role, owner, from, to)).thenReturn(true);
        when(statusPolicy.requiresReason(from, to)).thenReturn(comment != null);
        when(listingDao.update(any(Listing.class))).thenReturn(listing);
        when(mapper.toDto(listing)).thenReturn(expected);

        // Act
        ListingDto result = service.changeStatus(LISTING_ID, new ChangeListingStatusDto(to, comment), actor.getEmail());

        // Assert
        assertSame(expected, result);
        verify(statusPolicy).isAllowed(role, owner, from, to);
        verify(historyDao).save(any(ListingStatusHistory.class));
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void changeStatus_shouldThrowForbidden_whenPolicyRejectsTransition() {
        // Arrange
        User actor = user(OTHER_USER_ID, RoleType.USER, "visitor@example.com");
        Listing listing = listing(ListingStatusType.DRAFT, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(userRepository.findByEmail(actor.getEmail())).thenReturn(Optional.of(actor));
        when(statusPolicy.isAllowed(RoleType.USER, false, ListingStatusType.DRAFT, ListingStatusType.ACTIVE))
                .thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.changeStatus(LISTING_ID,
                new ChangeListingStatusDto(ListingStatusType.ACTIVE, null), actor.getEmail()));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(listingDao, never()).update(any());
        verify(historyDao, never()).save(any());
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void changeStatus_shouldThrowBadRequest_whenRequiredReasonIsMissing() {
        // Arrange
        User admin = user(OTHER_USER_ID, RoleType.ADMIN, ADMIN_EMAIL);
        Listing listing = listing(ListingStatusType.ACTIVE, user(OWNER_ID, RoleType.USER, OWNER_EMAIL));
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(userRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.of(admin));
        when(statusPolicy.isAllowed(RoleType.ADMIN, false, ListingStatusType.ACTIVE, ListingStatusType.BLOCKED))
                .thenReturn(true);
        when(statusPolicy.requiresReason(ListingStatusType.ACTIVE, ListingStatusType.BLOCKED)).thenReturn(true);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.changeStatus(LISTING_ID,
                new ChangeListingStatusDto(ListingStatusType.BLOCKED, "  "), ADMIN_EMAIL));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(listingDao, never()).update(any());
        verify(historyDao, never()).save(any());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void changeStatus_shouldReturnCurrentListing_whenStatusDoesNotChange() {
        // Arrange
        User owner = user(OWNER_ID, RoleType.USER, OWNER_EMAIL);
        Listing listing = listing(ListingStatusType.ACTIVE, owner);
        ListingDto expected = new ListingDto();
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(userRepository.findByEmail(OWNER_EMAIL)).thenReturn(Optional.of(owner));
        when(mapper.toDto(listing)).thenReturn(expected);

        // Act
        ListingDto result = service.changeStatus(LISTING_ID,
                new ChangeListingStatusDto(ListingStatusType.ACTIVE, null), OWNER_EMAIL);

        // Assert
        assertSame(expected, result);
        verify(historyDao, never()).save(any());
    }

    private static CreateListingDto createListingRequest() {
        CreateListingDto dto = new CreateListingDto();
        dto.setBuildingId(BUILDING_ID);
        dto.setTitle("listing draft");
        dto.setPrice(new BigDecimal("10000"));
        dto.setRenovation(RenovationType.NONE);
        dto.setPropertyType(PropertyType.APARTMENT);
        return dto;
    }

    private static User user(UUID id, RoleType role, String email) {
        User user = new User();
        user.setUserId(id);
        user.setEmail(email);
        user.setRole(role);
        return user;
    }

    private static Listing listing(ListingStatusType status, User seller) {
        Listing listing = new Listing();
        listing.setListingId(LISTING_ID);
        listing.setStatus(status);
        listing.setSeller(seller);
        return listing;
    }

    private record CreationOutcome(ListingDto dto, ListingStatusType status) { }
}
