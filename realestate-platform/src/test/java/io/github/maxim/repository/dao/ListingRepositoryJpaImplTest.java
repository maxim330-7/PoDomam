package io.github.maxim.repository.dao;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.controller.IntegrationTestContextInitializer;
import io.github.maxim.dto.ListingFilterDto;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.enums.WallMaterialType;
import io.github.maxim.repository.ListingRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestJpaConfig.class, initializers = IntegrationTestContextInitializer.class)
@TestPropertySource(properties = "encryption.key=unit-test-key-16")
@Transactional
//Класс тестов: проверяет объявлений.
class ListingRepositoryJpaImplTest {
    @Autowired private ListingRepository listingRepository;
    @Autowired private GenericDao<Listing, UUID> listingDao;
    @Autowired private GenericDao<User, UUID> userDao;
    @Autowired private GenericDao<Building, UUID> buildingDao;
    @Autowired private GenericDao<ListingStatusHistory, UUID> historyDao;
    @PersistenceContext private EntityManager entityManager;

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void search_shouldReturnPublicListingsInPriceRange_whenOnlyPublicIsTrue() {
        // Arrange
        User seller = user("public-search-seller");
        Building building = building();
        listingDao.save(listing("active-in-range", "150000", ListingStatusType.ACTIVE, seller, building));
        listingDao.save(listing("draft-in-range", "160000", ListingStatusType.DRAFT, seller, building));
        listingDao.save(listing("active-out-of-range", "350000", ListingStatusType.ACTIVE, seller, building));
        ListingFilterDto filter = new ListingFilterDto();
        filter.setMinPrice(new BigDecimal("100000"));
        filter.setMaxPrice(new BigDecimal("200000"));
        entityManager.flush();

        // Act
        List<Listing> result = listingRepository.search(filter, true, 0, 10);

        // Assert
        assertEquals(List.of("active-in-range"), result.stream().map(Listing::getTitle).toList());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void search_shouldIncludeNonPublicMatches_whenOnlyPublicIsFalse() {
        // Arrange
        User seller = user("staff-search-seller");
        Building building = building();
        listingDao.save(listing("active-match", "120000", ListingStatusType.ACTIVE, seller, building));
        listingDao.save(listing("draft-match", "140000", ListingStatusType.DRAFT, seller, building));
        ListingFilterDto filter = new ListingFilterDto();
        filter.setMinPrice(new BigDecimal("100000"));
        filter.setMaxPrice(new BigDecimal("200000"));
        entityManager.flush();

        // Act
        List<Listing> result = listingRepository.search(filter, false, 0, 10);

        // Assert
        assertEquals(2, result.size());
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void countSearch_shouldCountOnlyPublicMatches_whenOnlyPublicIsTrue() {
        // Arrange
        User seller = user("public-count-seller");
        Building building = building();
        listingDao.save(listing("count-active", "150000", ListingStatusType.ACTIVE, seller, building));
        listingDao.save(listing("count-draft", "160000", ListingStatusType.DRAFT, seller, building));
        ListingFilterDto filter = new ListingFilterDto();
        filter.setMinPrice(new BigDecimal("100000"));
        filter.setMaxPrice(new BigDecimal("200000"));
        entityManager.flush();

        // Act
        long result = listingRepository.countSearch(filter, true);

        // Assert
        assertEquals(1L, result);
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void search_shouldFilterByWallMaterial_whenBuildingHasSpecificMaterial() {
        // Arrange
        User seller = user("wall-material-filter-seller");
        Building brickBuilding = building(WallMaterialType.BRICK);
        Building panelBuilding = building(WallMaterialType.PANEL);
        listingDao.save(listing("brick-building-listing", "150000", ListingStatusType.ACTIVE, seller, brickBuilding));
        listingDao.save(listing("panel-building-listing", "160000", ListingStatusType.ACTIVE, seller, panelBuilding));
        ListingFilterDto filter = new ListingFilterDto();
        filter.setWallMaterial(WallMaterialType.BRICK);
        entityManager.flush();

        // Act
        List<Listing> result = listingRepository.search(filter, true, 0, 10);

        // Assert
        assertEquals(List.of("brick-building-listing"), result.stream().map(Listing::getTitle).toList());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void search_shouldFilterByMultipleRooms_whenRoomSetIsProvided() {
        // Arrange
        User seller = user("multiple-rooms-filter-seller");
        Building building = building();
        Listing oneRoom = listing("one-room-listing", "150000", ListingStatusType.ACTIVE, seller, building);
        oneRoom.setNumberOfRooms(1);
        listingDao.save(oneRoom);
        Listing twoRooms = listing("two-room-listing", "160000", ListingStatusType.ACTIVE, seller, building);
        twoRooms.setNumberOfRooms(2);
        listingDao.save(twoRooms);
        Listing threeRooms = listing("three-room-listing", "170000", ListingStatusType.ACTIVE, seller, building);
        threeRooms.setNumberOfRooms(3);
        listingDao.save(threeRooms);
        ListingFilterDto filter = new ListingFilterDto();
        filter.setNumberOfRooms(Set.of(1, 2));
        entityManager.flush();

        // Act
        List<Listing> result = listingRepository.search(filter, true, 0, 10);

        // Assert
        assertEquals(Set.of("one-room-listing", "two-room-listing"),
                result.stream().map(Listing::getTitle).collect(java.util.stream.Collectors.toSet()));
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void existsByBuildingIdAndPropertyType_shouldReturnTrue_whenHouseListingExists() {
        // Arrange
        User seller = user("house-exists-seller");
        Building building = building();
        Listing house = listing("existing-house", "150000", ListingStatusType.DRAFT, seller, building);
        house.setPropertyType(PropertyType.HOUSE);
        listingDao.save(house);
        entityManager.flush();

        // Act
        boolean result = listingRepository.existsByBuildingIdAndPropertyType(building.getBuildingId(), PropertyType.HOUSE);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void existsByBuildingIdAndPropertyType_shouldReturnFalse_whenListingIsDeleted() {
        // Arrange
        User seller = user("deleted-house-seller");
        Building building = building();
        Listing house = listing("deleted-house", "150000", ListingStatusType.HIDDEN, seller, building);
        house.setPropertyType(PropertyType.HOUSE);
        house.setDeletedAt(LocalDateTime.now());
        listingDao.save(house);
        entityManager.flush();

        // Act
        boolean result = listingRepository.existsByBuildingIdAndPropertyType(building.getBuildingId(), PropertyType.HOUSE);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void existsByBuildingIdAndPropertyType_shouldReturnFalse_whenListingIsApartment() {
        // Arrange
        User seller = user("apartment-house-check-seller");
        Building building = building();
        listingDao.save(listing("apartment-listing", "150000", ListingStatusType.DRAFT, seller, building));
        entityManager.flush();

        // Act
        boolean result = listingRepository.existsByBuildingIdAndPropertyType(building.getBuildingId(), PropertyType.HOUSE);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findBySellerId_shouldReturnRequestedSellerListings_whenSellerHasListings() {
        // Arrange
        User seller = user("owner-listings-seller");
        User otherSeller = user("other-listings-seller");
        Building building = building();
        listingDao.save(listing("owner-listing", "250000", ListingStatusType.DRAFT, seller, building));
        listingDao.save(listing("other-listing", "250000", ListingStatusType.ACTIVE, otherSeller, building));
        entityManager.flush();

        // Act
        List<Listing> result = listingRepository.findBySellerId(seller.getUserId(), 0, 10);

        // Assert
        assertEquals(List.of("owner-listing"), result.stream().map(Listing::getTitle).toList());
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void countBySellerId_shouldCountListingsForSeller_whenListingsExist() {
        // Arrange
        User seller = user("owner-count-seller");
        Building building = building();
        listingDao.save(listing("owner-count-one", "100000", ListingStatusType.DRAFT, seller, building));
        listingDao.save(listing("owner-count-two", "200000", ListingStatusType.HIDDEN, seller, building));
        entityManager.flush();

        // Act
        long result = listingRepository.countBySellerId(seller.getUserId());

        // Assert
        assertEquals(2L, result);
    }

    //Проверяет успешный сценарий: выполнение сценария выполняется ожидаемо.
    @Test
    void hideActiveBySeller_shouldHideOnlyActiveListings_whenSellerIsBlocked() {
        // Arrange
        User seller = user("hide-active-seller");
        Building building = building();
        Listing active = listing("active-to-hide", "100000", ListingStatusType.ACTIVE, seller, building);
        listingDao.save(active);
        listingDao.save(listing("draft-to-keep", "200000", ListingStatusType.DRAFT, seller, building));
        entityManager.flush();

        // Act
        int updatedRows = listingRepository.hideActiveBySeller(seller.getUserId());

        // Assert
        entityManager.clear();
        assertEquals(new HideOutcome(1, ListingStatusType.HIDDEN),
                new HideOutcome(updatedRows, listingDao.find(active.getListingId()).getStatus()));
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findByIdWithBuilding_shouldReturnListingWithBuilding_whenListingExists() {
        // Arrange
        User seller = user("fetch-building-seller");
        Building building = building();
        Listing saved = listingDao.save(listing("building-fetch", "175000", ListingStatusType.DRAFT, seller, building));
        entityManager.flush();
        entityManager.clear();

        // Act
        Listing result = listingRepository.findByIdWithBuilding(saved.getListingId()).orElseThrow();

        // Assert
        assertEquals("Тверская", result.getBuilding().getStreet());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findModerationQueue_shouldReturnOnlyModerationListingsInFifoOrder_whenListingReturnsToQueue() {
        // Arrange
        User seller = user("moderation-queue-seller");
        Building building = building();
        Listing firstModeration = listingDao.save(
                listing("first-moderation", "150000", ListingStatusType.MODERATION, seller, building));
        Listing returnedToModeration = listingDao.save(
                listing("returned-moderation", "160000", ListingStatusType.MODERATION, seller, building));
        listingDao.save(listing("draft-not-in-queue", "170000", ListingStatusType.DRAFT, seller, building));
        listingDao.save(listing("active-not-in-queue", "180000", ListingStatusType.ACTIVE, seller, building));
        saveHistory(firstModeration, ListingStatusType.DRAFT, ListingStatusType.MODERATION,
                LocalDateTime.of(2026, 1, 1, 10, 0));
        saveHistory(returnedToModeration, ListingStatusType.DRAFT, ListingStatusType.MODERATION,
                LocalDateTime.of(2026, 1, 1, 10, 5));
        saveHistory(returnedToModeration, ListingStatusType.MODERATION, ListingStatusType.DRAFT,
                LocalDateTime.of(2026, 1, 1, 11, 0));
        saveHistory(returnedToModeration, ListingStatusType.DRAFT, ListingStatusType.MODERATION,
                LocalDateTime.of(2026, 1, 1, 12, 0));
        entityManager.flush();
        entityManager.clear();

        // Act
        List<Listing> result = listingRepository.findModerationQueue(0, 10);

        // Assert
        assertEquals(List.of("first-moderation", "returned-moderation"),
                result.stream().map(Listing::getTitle).toList());
    }

    private void saveHistory(Listing listing, ListingStatusType oldStatus, ListingStatusType newStatus,
                             LocalDateTime updatedAt) {
        ListingStatusHistory history = new ListingStatusHistory();
        history.setListing(listing);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setUpdatedAt(updatedAt);
        historyDao.save(history);
    }

    private User user(String login) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        user.setLastName("Смирнов");
        user.setPasswordHash("encoded-password");
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(RoleType.USER);
        user.setBlocked(false);
        return userDao.save(user);
    }

    private Building building() {
        return building(WallMaterialType.BRICK);
    }

    private Building building(WallMaterialType wallMaterial) {
        Building building = new Building();
        building.setWallMaterial(wallMaterial);
        building.setFloorsTotal(9);
        building.setCountry("Россия");
        building.setRegion("Московская область");
        building.setLocality("Москва");
        building.setStreet("Тверская");
        building.setHouseNumber("12");
        building.setElevator(ElevatorType.NONE);
        building.setParking(ParkingType.NONE);
        building.setCreatedAt(LocalDateTime.now());
        return buildingDao.save(building);
    }

    private static Listing listing(String title, String price, ListingStatusType status, User seller, Building building) {
        Listing listing = new Listing();
        listing.setTitle(title);
        listing.setPrice(new BigDecimal(price));
        listing.setSeller(seller);
        listing.setBuilding(building);
        listing.setIsPrimaryMarket(false);
        listing.setIsRent(false);
        listing.setRenovation(RenovationType.NONE);
        listing.setPropertyType(PropertyType.APARTMENT);
        listing.setStatus(status);
        listing.setCreatedAt(LocalDateTime.now());
        return listing;
    }

    private record HideOutcome(int updatedRows, ListingStatusType status) { }
}
