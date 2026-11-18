package io.github.maxim.repository.dao;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.config.TestJpaConfig;
import io.github.maxim.controller.IntegrationTestContextInitializer;
import io.github.maxim.entity.BlockedUser;
import io.github.maxim.entity.Building;
import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Favorite;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.entity.ListingStats;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.Message;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ElevatorType;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.ParkingType;
import io.github.maxim.enums.PropertyType;
import io.github.maxim.enums.RenovationType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.enums.WallMaterialType;
import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.FavoriteRepository;
import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.MessageRepository;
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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestJpaConfig.class, initializers = IntegrationTestContextInitializer.class)
@TestPropertySource(properties = "encryption.key=unit-test-key-16")
@Transactional
//Класс тестов: проверяет специализированных запросов DAO.
class CustomRepositoryQueriesTest {
    @Autowired private BlockedUserRepository blockedUserRepository;
    @Autowired private DialogRepository dialogRepository;
    @Autowired private FavoriteRepository favoriteRepository;
    @Autowired private ListingImageRepository listingImageRepository;
    @Autowired private ListingStatsRepository listingStatsRepository;
    @Autowired private ListingStatusHistoryRepository historyRepository;
    @Autowired private MessageRepository messageRepository;
    @Autowired private GenericDao<User, UUID> userDao;
    @Autowired private GenericDao<Building, UUID> buildingDao;
    @Autowired private GenericDao<Listing, UUID> listingDao;
    @Autowired private GenericDao<BlockedUser, BlockedUser.BlockedUserId> blockedUserDao;
    @Autowired private GenericDao<Dialog, UUID> dialogDao;
    @Autowired private GenericDao<Favorite, Favorite.FavoriteId> favoriteDao;
    @Autowired private GenericDao<ListingImage, UUID> imageDao;
    @Autowired private GenericDao<ListingStats, UUID> statsDao;
    @Autowired private GenericDao<ListingStatusHistory, UUID> historyDao;
    @Autowired private GenericDao<Message, UUID> messageDao;
    @PersistenceContext private EntityManager entityManager;

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findBlockByParticipants_shouldFindMatchingBlock_whenPairExists() {
        // Arrange
        User blocker = user("blocker");
        User blocked = user("blocked");
        BlockedUser block = block(blocker, blocked);

        // Act
        Optional<BlockedUser> result = blockedUserRepository.findByBlockedByUserIdAndBlockedUserId(
                blocker.getUserId(), blocked.getUserId());

        // Assert
        assertEquals(block.getId(), result.orElseThrow().getId());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findBlocksByInitiator_shouldReturnOnlyInitiatorsBlocks_whenMultipleUsersHaveBlocks() {
        // Arrange
        User blocker = user("block-list-owner");
        User target = user("block-list-target");
        User other = user("block-list-other");
        block(blocker, target);
        block(other, target);

        // Act
        List<BlockedUser> result = blockedUserRepository.findByBlockedByUserId(blocker.getUserId());

        // Assert
        assertEquals(List.of(blocker.getUserId()), result.stream().map(row -> row.getBlockedBy().getUserId()).toList());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findBlockersOfUser_shouldReturnUsersWhoBlockedTarget_whenBlocksExist() {
        // Arrange
        User blocker = user("blocker-of-target");
        User target = user("blocked-target");
        block(blocker, target);

        // Act
        List<BlockedUser> result = blockedUserRepository.findBlockersOf(target.getUserId());

        // Assert
        assertEquals(List.of(blocker.getUserId()), result.stream().map(row -> row.getBlockedBy().getUserId()).toList());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteBlock_shouldRemoveOnlyMatchingBlock_whenPairIsProvided() {
        // Arrange
        User blocker = user("delete-blocker");
        User target = user("delete-target");
        block(blocker, target);

        // Act
        blockedUserRepository.deleteByBlockedByUserIdAndBlockedUserId(blocker.getUserId(), target.getUserId());

        // Assert
        assertTrue(blockedUserRepository.findByBlockedByUserIdAndBlockedUserId(
                blocker.getUserId(), target.getUserId()).isEmpty());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findAccessibleDialogs_shouldIncludeBuyerDialogsAndCountThem_whenBuyerHasSupportDialog() {
        // Arrange
        User buyer = user("accessible-dialog-buyer");
        dialog(buyer, null, null);
        entityManager.flush();

        // Act
        List<Dialog> result = dialogRepository.findAccessibleByUserId(buyer.getUserId(), 0, 10);

        // Assert
        assertEquals(new DialogPageOutcome(1, 1),
                new DialogPageOutcome(result.size(), dialogRepository.countAccessibleByUserId(buyer.getUserId())));
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findByListingAndBuyer_shouldReturnMatchingDialog_whenPairExists() {
        // Arrange
        User seller = user("listing-dialog-seller");
        User buyer = user("listing-dialog-buyer");
        Listing listing = listing(seller, "listing-dialog");
        Dialog saved = dialog(buyer, listing, null);

        // Act
        Optional<Dialog> result = dialogRepository.findByListingIdAndBuyerId(listing.getListingId(), buyer.getUserId());

        // Assert
        assertEquals(saved.getDialogId(), result.orElseThrow().getDialogId());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findSupportDialogByBuyer_shouldFindSupportDialog_whenBuyerHasOne() {
        // Arrange
        User buyer = user("support-dialog-buyer");
        Dialog saved = dialog(buyer, null, null);

        // Act
        Optional<Dialog> result = dialogRepository.findSupportDialogByBuyerId(buyer.getUserId());

        // Assert
        assertEquals(saved.getDialogId(), result.orElseThrow().getDialogId());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findAllSupportDialogs_shouldReturnSupportQueueAndCount_whenQueueContainsListinglessDialogs() {
        // Arrange
        User buyer = user("support-queue-buyer");
        User seller = user("support-queue-seller");
        dialog(buyer, null, null);
        dialog(user("support-queue-second-buyer"), null, null);
        dialog(buyer, listing(seller, "regular-listing-dialog"), null);
        entityManager.flush();

        // Act
        List<Dialog> result = dialogRepository.findAllSupportDialogs(0, 10);

        // Assert
        assertEquals(new DialogPageOutcome(2, 2),
                new DialogPageOutcome(result.size(), dialogRepository.countAllSupportDialogs()));
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void countDialogsByListing_shouldCountMatchingListingDialogs_whenOtherDialogsExist() {
        // Arrange
        User seller = user("dialog-count-seller");
        User buyer = user("dialog-count-buyer");
        Listing listing = listing(seller, "dialog-count-listing");
        dialog(buyer, listing, null);
        dialog(user("dialog-count-other-buyer"), null, null);

        // Act
        long result = dialogRepository.countByListingId(listing.getListingId());

        // Assert
        assertEquals(1L, result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void existsFavorite_shouldReturnTrue_whenCurrentViewerFavoritedListing() {
        // Arrange
        User owner = user("favorite-query-owner");
        User viewer = user("favorite-query-viewer");
        Listing listing = listing(owner, "favorite-query-listing");
        favorite(viewer, listing);

        // Act
        boolean result = favoriteRepository.existsById(listing.getListingId(), viewer.getEmail());

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void existsFavorite_shouldReturnFalse_whenViewerEmailIsNull() {
        // Arrange
        UUID listingId = UUID.randomUUID();

        // Act
        boolean result = favoriteRepository.existsById(listingId, null);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findFavoriteByCompositeKey_shouldReturnFavorite_whenFavoriteExists() {
        // Arrange
        User owner = user("favorite-key-owner");
        User viewer = user("favorite-key-viewer");
        Listing listing = listing(owner, "favorite-key-listing");
        Favorite saved = favorite(viewer, listing);

        // Act
        Optional<Favorite> result = favoriteRepository.findByListingIdAndUserId(listing.getListingId(), viewer.getUserId());

        // Assert
        assertEquals(saved.getId(), result.orElseThrow().getId());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findFavoritesByUser_shouldReturnOnlyUsersRows_whenFavoritesExist() {
        // Arrange
        User owner = user("favorites-owner");
        User viewer = user("favorites-viewer");
        Listing first = listing(owner, "favorites-first");
        Listing second = listing(owner, "favorites-second");
        favorite(viewer, first);
        favorite(user("favorites-other-viewer"), second);

        // Act
        List<Favorite> result = favoriteRepository.findByUserId(viewer.getUserId());

        // Assert
        assertEquals(List.of(viewer.getUserId()), result.stream().map(row -> row.getUser().getUserId()).distinct().toList());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteFavorite_shouldDeleteMatchingCompositeKey_whenListingAndUserAreProvided() {
        // Arrange
        User owner = user("favorite-delete-owner");
        User viewer = user("favorite-delete-viewer");
        Listing listing = listing(owner, "favorite-delete-listing");
        favorite(viewer, listing);

        // Act
        favoriteRepository.deleteByListingIdAndUserId(listing.getListingId(), viewer.getUserId());

        // Assert
        assertTrue(favoriteRepository.findByListingIdAndUserId(listing.getListingId(), viewer.getUserId()).isEmpty());
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void countFavoritesByListing_shouldCountOnlyMatchingListing_whenOtherFavoritesExist() {
        // Arrange
        User owner = user("favorite-count-owner");
        User firstViewer = user("favorite-count-first-viewer");
        User secondViewer = user("favorite-count-second-viewer");
        Listing listing = listing(owner, "favorite-count-listing");
        favorite(firstViewer, listing);
        favorite(secondViewer, listing);

        // Act
        long result = favoriteRepository.countByListingId(listing.getListingId());

        // Assert
        assertEquals(2L, result);
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findImagesByListing_shouldReturnImagesOrderedBySortOrder_whenListingHasImages() {
        // Arrange
        Listing listing = listing(user("image-query-owner"), "image-query-listing");
        image(listing, 2);
        image(listing, 1);

        // Act
        List<ListingImage> result = listingImageRepository.findByListingId(listing.getListingId());

        // Assert
        assertEquals(List.of(1, 2), result.stream().map(ListingImage::getSortOrder).toList());
    }

    //Проверяет успешный сценарий: выполнение сценария выполняется ожидаемо.
    @Test
    void incrementViews_shouldIncreaseViews_whenStatsExist() {
        // Arrange
        Listing listing = listing(user("view-count-owner"), "view-count-listing");
        ListingStats stats = stats(listing, 0L, 0L);

        // Act
        listingStatsRepository.incrementViews(listing.getListingId());
        entityManager.refresh(stats);

        // Assert
        assertEquals(1L, stats.getViews());
    }

    //Проверяет успешный сценарий: выполнение сценария выполняется ожидаемо.
    @Test
    void incrementImpressions_shouldIncreaseEachRequestedListing_whenStatsExist() {
        // Arrange
        Listing firstListing = listing(user("impression-first-owner"), "impression-first");
        Listing secondListing = listing(user("impression-second-owner"), "impression-second");
        ListingStats first = stats(firstListing, 0L, 0L);
        ListingStats second = stats(secondListing, 0L, 0L);

        // Act
        listingStatsRepository.incrementImpressions(List.of(firstListing.getListingId(), secondListing.getListingId()));
        entityManager.refresh(first);
        entityManager.refresh(second);

        // Assert
        assertEquals(List.of(1L, 1L), List.of(first.getImpressions(), second.getImpressions()));
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findHistoryByListing_shouldReturnOnlyRequestedListingRows_whenEntriesExist() {
        // Arrange
        User actor = user("history-query-actor");
        Listing firstListing = listing(actor, "history-query-first");
        Listing secondListing = listing(actor, "history-query-second");
        history(firstListing, actor, LocalDateTime.now());
        history(secondListing, actor, LocalDateTime.now());

        // Act
        List<ListingStatusHistory> result = historyRepository.findByListingId(firstListing.getListingId());

        // Assert
        assertEquals(List.of(firstListing.getListingId()), result.stream()
                .map(row -> row.getListing().getListingId()).toList());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void findMessagesByDialog_shouldReturnOrderedPageAndCount_whenDialogHasMessages() {
        // Arrange
        User buyer = user("message-query-buyer");
        Dialog dialog = dialog(buyer, null, null);
        message(dialog, buyer, LocalDateTime.now().minusMinutes(2));
        message(dialog, buyer, LocalDateTime.now().minusMinutes(1));

        // Act
        List<Message> result = messageRepository.findByDialogId(dialog.getDialogId(), 0, 10);

        // Assert
        assertEquals(new MessagePageOutcome(2, 2),
                new MessagePageOutcome(result.size(), messageRepository.countByDialogId(dialog.getDialogId())));
    }

    private User user(String suffix) {
        User user = new User();
        user.setFirstName("Иван");
        user.setLastName("Петров");
        user.setLogin(suffix + "-" + UUID.randomUUID());
        user.setEmail(suffix + "-" + UUID.randomUUID() + "@example.com");
        user.setPasswordHash("encoded-password");
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(RoleType.USER);
        user.setBlocked(false);
        return userDao.save(user);
    }

    private Building building() {
        Building building = new Building();
        building.setWallMaterial(WallMaterialType.BRICK);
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

    private Listing listing(User seller, String title) {
        Listing listing = new Listing();
        listing.setSeller(seller);
        listing.setBuilding(building());
        listing.setTitle(title);
        listing.setPrice(new BigDecimal("10000"));
        listing.setIsPrimaryMarket(false);
        listing.setIsRent(false);
        listing.setTotalArea(new BigDecimal("45.0"));
        listing.setRenovation(RenovationType.NONE);
        listing.setPropertyType(PropertyType.APARTMENT);
        listing.setStatus(ListingStatusType.ACTIVE);
        listing.setCreatedAt(LocalDateTime.now());
        return listingDao.save(listing);
    }

    private BlockedUser block(User blocker, User blocked) {
        BlockedUser block = new BlockedUser();
        block.setId(new BlockedUser.BlockedUserId(blocker.getUserId(), blocked.getUserId()));
        block.setBlockedBy(blocker);
        block.setBlocked(blocked);
        block.setBlockingAt(LocalDateTime.now());
        return blockedUserDao.save(block);
    }

    private Dialog dialog(User buyer, Listing listing, User assignedAdmin) {
        Dialog dialog = new Dialog();
        dialog.setBuyer(buyer);
        dialog.setListing(listing);
        dialog.setAssignedAdmin(assignedAdmin);
        dialog.setCreatedAt(LocalDateTime.now());
        return dialogDao.save(dialog);
    }

    private Favorite favorite(User user, Listing listing) {
        Favorite favorite = new Favorite();
        favorite.setId(new Favorite.FavoriteId(listing.getListingId(), user.getUserId()));
        favorite.setListing(listing);
        favorite.setUser(user);
        favorite.setCreatedAt(LocalDateTime.now());
        return favoriteDao.save(favorite);
    }

    private ListingImage image(Listing listing, int order) {
        ListingImage image = new ListingImage();
        image.setListing(listing);
        image.setSortOrder(order);
        image.setImageUrl("https://example.test/image-" + order + ".jpg");
        return imageDao.save(image);
    }

    private ListingStats stats(Listing listing, long impressions, long views) {
        ListingStats stats = new ListingStats();
        stats.setListingId(listing.getListingId());
        stats.setListing(listing);
        stats.setImpressions(impressions);
        stats.setViews(views);
        stats.setUpdatedAt(LocalDateTime.now());
        return statsDao.save(stats);
    }

    private ListingStatusHistory history(Listing listing, User actor, LocalDateTime updatedAt) {
        ListingStatusHistory history = new ListingStatusHistory();
        history.setListing(listing);
        history.setUpdatedBy(actor);
        history.setOldStatus(ListingStatusType.DRAFT);
        history.setNewStatus(ListingStatusType.ACTIVE);
        history.setUpdatedAt(updatedAt);
        history.setDescription("Объявление опубликовано");
        return historyDao.save(history);
    }

    private Message message(Dialog dialog, User sender, LocalDateTime sentAt) {
        Message message = new Message();
        message.setDialog(dialog);
        message.setSender(sender);
        message.setEncryptedText("Текст сообщения");
        message.setIsRead(false);
        message.setSentAt(sentAt);
        return messageDao.save(message);
    }

    private record DialogPageOutcome(int pageSize, long totalCount) { }
    private record MessagePageOutcome(int pageSize, long totalCount) { }
}
