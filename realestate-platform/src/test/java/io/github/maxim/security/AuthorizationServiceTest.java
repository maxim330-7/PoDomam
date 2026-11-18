package io.github.maxim.security;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.entity.BlockedUser;
import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.Message;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
//Класс тестов: проверяет аутентификации и регистрации.
class AuthorizationServiceTest {
    private static final String BUYER_EMAIL = "buyer@example.com";
    private static final UUID BUYER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID SELLER_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID LISTING_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final UUID RESOURCE_ID = UUID.fromString("00000000-0000-0000-0000-000000000004");

    @Mock private UserRepository users;
    @Mock private GenericDao<Listing, UUID> listingDao;
    @Mock private GenericDao<ListingImage, UUID> imageDao;
    @Mock private GenericDao<Dialog, UUID> dialogDao;
    @Mock private GenericDao<Message, UUID> messageDao;
    @Mock private GenericDao<ListingStatusHistory, UUID> historyDao;
    @Mock private BlockedUserRepository blocks;
    private AuthorizationService authorization;

    @BeforeEach
    void setUp() {
        authorization = new AuthorizationService(
                users,
                listingDao,
                imageDao,
                dialogDao,
                messageDao,
                historyDao,
                blocks
        );
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getCurrentUserId_shouldReturnUserId_whenEmailExists() {
        // Arrange
        User buyer = user(BUYER_ID, RoleType.USER);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer));

        // Act
        UUID result = authorization.getCurrentUserId(BUYER_EMAIL);

        // Assert
        assertEquals(BUYER_ID, result);
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getCurrentUserId_shouldThrowNotFound_whenEmailDoesNotExist() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> authorization.getCurrentUserId(BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isCurrentUser_shouldReturnTrue_whenIdsMatch() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.isCurrentUser(BUYER_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет: проверка условия или подсчёт при отсутствии записи, ожидается 404.
    @Test
    void isCurrentUser_shouldReturnFalse_whenUserDoesNotExist() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.empty());

        // Act
        boolean result = authorization.isCurrentUser(BUYER_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isAccountWritable_shouldReturnTrue_whenUserIsActiveAndUnblocked() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.isAccountWritable(BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isAccountWritable_shouldReturnFalse_whenUserIsBlocked() {
        // Arrange
        User buyer = user(BUYER_ID, RoleType.USER);
        buyer.setBlocked(true);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer));

        // Act
        boolean result = authorization.isAccountWritable(BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isAccountWritable_shouldReturnFalse_whenUserIsDeleted() {
        // Arrange
        User buyer = user(BUYER_ID, RoleType.USER);
        buyer.setDeletedAt(java.time.LocalDateTime.now());
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer));

        // Act
        boolean result = authorization.isAccountWritable(BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isAccountNotDeleted_shouldReturnTrue_whenUserIsActive() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.isAccountNotDeleted(BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isAccountNotDeleted_shouldReturnFalse_whenUserIsDeleted() {
        // Arrange
        User buyer = user(BUYER_ID, RoleType.USER);
        buyer.setDeletedAt(java.time.LocalDateTime.now());
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer));

        // Act
        boolean result = authorization.isAccountNotDeleted(BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isListingOwner_shouldReturnTrue_whenUserOwnsListing() {
        // Arrange
        User seller = user(SELLER_ID, RoleType.USER);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(seller));
        when(listingDao.find(LISTING_ID)).thenReturn(listing(seller, ListingStatusType.ACTIVE));

        // Act
        boolean result = authorization.isListingOwner(LISTING_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет: проверка условия или подсчёт при отсутствии записи, ожидается 404.
    @Test
    void isListingOwner_shouldReturnFalse_whenListingDoesNotExist() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));
        when(listingDao.find(LISTING_ID)).thenReturn(null);

        // Act
        boolean result = authorization.isListingOwner(LISTING_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет: проверка условия или подсчёт отклоняется без верной аутентификации.
    @Test
    void canReadListing_shouldAllowPublicListing_whenViewerIsAnonymous() {
        // Arrange
        when(listingDao.find(LISTING_ID)).thenReturn(listing(user(SELLER_ID, RoleType.USER), ListingStatusType.ACTIVE));

        // Act
        boolean result = authorization.canReadListing(LISTING_ID, null);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadListing_shouldAllowPrivateListing_whenViewerIsOwner() {
        // Arrange
        User seller = user(SELLER_ID, RoleType.USER);
        Listing listing = listing(seller, ListingStatusType.DRAFT);
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(seller));

        // Act
        boolean result = authorization.canReadListing(LISTING_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadListing_shouldDenyPrivateListing_whenViewerIsNotOwner() {
        // Arrange
        when(listingDao.find(LISTING_ID)).thenReturn(listing(user(SELLER_ID, RoleType.USER), ListingStatusType.DRAFT));
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canReadListing(LISTING_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет: проверка условия или подсчёт при отсутствии записи, ожидается 404.
    @Test
    void canReadListing_shouldDeny_whenListingDoesNotExist() {
        // Arrange
        when(listingDao.find(LISTING_ID)).thenReturn(null);

        // Act
        boolean result = authorization.canReadListing(LISTING_ID, null);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canManageListingImage_shouldAllow_whenViewerIsStaff() {
        // Arrange
        ListingImage image = image(listing(user(SELLER_ID, RoleType.USER), ListingStatusType.DRAFT));
        when(imageDao.find(RESOURCE_ID)).thenReturn(image);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.ADMIN)));

        // Act
        boolean result = authorization.canManageListingImage(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет: проверка условия или подсчёт при отсутствии записи, ожидается 404.
    @Test
    void canManageListingImage_shouldDeny_whenImageDoesNotExist() {
        // Arrange
        when(imageDao.find(RESOURCE_ID)).thenReturn(null);

        // Act
        boolean result = authorization.canManageListingImage(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadImage_shouldAllowPublicImage_whenListingIsActive() {
        // Arrange
        when(imageDao.find(RESOURCE_ID)).thenReturn(image(listing(user(SELLER_ID, RoleType.USER), ListingStatusType.ACTIVE)));

        // Act
        boolean result = authorization.canReadImage(RESOURCE_ID, null);

        // Assert
        assertTrue(result);
    }

    //Проверяет: проверка условия или подсчёт при отсутствии записи, ожидается 404.
    @Test
    void canReadImage_shouldDeny_whenImageDoesNotExist() {
        // Arrange
        when(imageDao.find(RESOURCE_ID)).thenReturn(null);

        // Act
        boolean result = authorization.canReadImage(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadListingStats_shouldAllow_whenViewerIsAdmin() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.ADMIN)));

        // Act
        boolean result = authorization.canReadListingStats(LISTING_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadListingStats_shouldDeny_whenViewerIsNotAdminOrOwner() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));
        when(listingDao.find(LISTING_ID)).thenReturn(listing(user(SELLER_ID, RoleType.USER), ListingStatusType.ACTIVE));

        // Act
        boolean result = authorization.canReadListingStats(LISTING_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadStatusHistoryEntry_shouldAllow_whenViewerIsModerator() {
        // Arrange
        ListingStatusHistory history = new ListingStatusHistory();
        history.setListing(listing(user(SELLER_ID, RoleType.USER), ListingStatusType.DRAFT));
        when(historyDao.find(RESOURCE_ID)).thenReturn(history);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.MODERATOR)));

        // Act
        boolean result = authorization.canReadStatusHistoryEntry(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет: проверка условия или подсчёт при отсутствии записи, ожидается 404.
    @Test
    void canReadStatusHistoryEntry_shouldDeny_whenEntryDoesNotExist() {
        // Arrange
        when(historyDao.find(RESOURCE_ID)).thenReturn(null);

        // Act
        boolean result = authorization.canReadStatusHistoryEntry(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadListingStatusHistory_shouldAllow_whenViewerIsStaff() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.MODERATOR)));

        // Act
        boolean result = authorization.canReadListingStatusHistory(LISTING_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isBlockInitiator_shouldMatchCurrentUserCheck() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.isBlockInitiator(BUYER_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isBlockedUser_shouldMatchCurrentUserCheck() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.isBlockedUser(BUYER_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadDialog_shouldAllow_whenActorIsBuyer() {
        // Arrange
        Dialog dialog = new Dialog();
        dialog.setBuyer(user(BUYER_ID, RoleType.USER));
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canReadDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadDialog_shouldDeny_whenActorIsNotParticipant() {
        // Arrange
        Dialog dialog = new Dialog();
        dialog.setBuyer(user(SELLER_ID, RoleType.USER));
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canReadDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canClaimSupportDialog_shouldAllow_whenUnassignedAndActorIsActiveStaff() {
        // Arrange
        Dialog dialog = new Dialog();
        dialog.setBuyer(user(SELLER_ID, RoleType.USER));
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.ADMIN)));

        // Act
        boolean result = authorization.canClaimSupportDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет: проверка условия или подсчёт повторно использует существующую запись.
    @Test
    void canClaimSupportDialog_shouldDeny_whenDialogIsAlreadyAssigned() {
        // Arrange
        Dialog dialog = new Dialog();
        dialog.setAssignedAdmin(user(SELLER_ID, RoleType.ADMIN));
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.ADMIN)));

        // Act
        boolean result = authorization.canClaimSupportDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReleaseSupportDialog_shouldAllow_whenSupportDialogIsAssignedToActor() {
        // Arrange
        User staff = user(BUYER_ID, RoleType.MODERATOR);
        Dialog dialog = new Dialog();
        dialog.setAssignedAdmin(staff);
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(staff));

        // Act
        boolean result = authorization.canReleaseSupportDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReleaseSupportDialog_shouldDeny_whenDialogIsAssignedToAnotherStaffMember() {
        // Arrange
        Dialog dialog = new Dialog();
        dialog.setAssignedAdmin(user(SELLER_ID, RoleType.ADMIN));
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.MODERATOR)));

        // Act
        boolean result = authorization.canReleaseSupportDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReleaseSupportDialog_shouldDeny_whenDialogIsUnassigned() {
        // Arrange
        when(dialogDao.find(RESOURCE_ID)).thenReturn(new Dialog());
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.MODERATOR)));

        // Act
        boolean result = authorization.canReleaseSupportDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReleaseSupportDialog_shouldDeny_whenDialogIsNotSupportDialog() {
        // Arrange
        Dialog dialog = new Dialog();
        dialog.setAssignedAdmin(user(BUYER_ID, RoleType.MODERATOR));
        dialog.setListing(listing(user(SELLER_ID, RoleType.USER), ListingStatusType.ACTIVE));
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.MODERATOR)));

        // Act
        boolean result = authorization.canReleaseSupportDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReleaseSupportDialog_shouldDeny_whenActorIsDeleted() {
        // Arrange
        User staff = user(BUYER_ID, RoleType.MODERATOR);
        staff.setDeletedAt(java.time.LocalDateTime.now());
        Dialog dialog = new Dialog();
        dialog.setAssignedAdmin(staff);
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(staff));

        // Act
        boolean result = authorization.canReleaseSupportDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReleaseSupportDialog_shouldDeny_whenActorIsBlocked() {
        // Arrange
        User staff = user(BUYER_ID, RoleType.MODERATOR);
        staff.setBlocked(true);
        Dialog dialog = new Dialog();
        dialog.setAssignedAdmin(staff);
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(staff));

        // Act
        boolean result = authorization.canReleaseSupportDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canCreateDialog_shouldAllowSupportDialog_whenBuyerIsCurrentAndActive() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canCreateDialog(BUYER_ID, null, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canCreateDialog_shouldAllowListingDialog_whenListingIsPublicAndUnblocked() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));
        when(listingDao.find(LISTING_ID)).thenReturn(listing(user(SELLER_ID, RoleType.USER), ListingStatusType.ACTIVE));
        when(blocks.findByBlockedByUserIdAndBlockedUserId(BUYER_ID, SELLER_ID)).thenReturn(Optional.empty());
        when(blocks.findByBlockedByUserIdAndBlockedUserId(SELLER_ID, BUYER_ID)).thenReturn(Optional.empty());

        // Act
        boolean result = authorization.canCreateDialog(BUYER_ID, LISTING_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canCreateDialog_shouldDeny_whenSellerBlockedBuyer() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));
        when(listingDao.find(LISTING_ID)).thenReturn(listing(user(SELLER_ID, RoleType.USER), ListingStatusType.ACTIVE));
        when(blocks.findByBlockedByUserIdAndBlockedUserId(BUYER_ID, SELLER_ID)).thenReturn(Optional.empty());
        when(blocks.findByBlockedByUserIdAndBlockedUserId(SELLER_ID, BUYER_ID)).thenReturn(Optional.of(new BlockedUser()));

        // Act
        boolean result = authorization.canCreateDialog(BUYER_ID, LISTING_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canCreateDialog_shouldDeny_whenBuyerBlockedSeller() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));
        when(listingDao.find(LISTING_ID)).thenReturn(listing(user(SELLER_ID, RoleType.USER), ListingStatusType.ACTIVE));
        when(blocks.findByBlockedByUserIdAndBlockedUserId(BUYER_ID, SELLER_ID)).thenReturn(Optional.of(new BlockedUser()));

        // Act
        boolean result = authorization.canCreateDialog(BUYER_ID, LISTING_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canCreateDialog_shouldDeny_whenBuyerIdDoesNotMatchAuthenticatedUser() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canCreateDialog(SELLER_ID, LISTING_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
        verify(listingDao, never()).find(LISTING_ID);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canStartDialogWith_shouldAllow_whenUsersAreDistinctAndUnblocked() {
        // Arrange
        when(blocks.findByBlockedByUserIdAndBlockedUserId(BUYER_ID, SELLER_ID)).thenReturn(Optional.empty());
        when(blocks.findByBlockedByUserIdAndBlockedUserId(SELLER_ID, BUYER_ID)).thenReturn(Optional.empty());

        // Act
        boolean result = authorization.canStartDialogWith(BUYER_ID, SELLER_ID);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canStartDialogWith_shouldDeny_whenIdsAreEqual() {
        // Arrange
        // Act
        boolean result = authorization.canStartDialogWith(BUYER_ID, BUYER_ID);

        // Assert
        assertFalse(result);
        verify(blocks, never()).findByBlockedByUserIdAndBlockedUserId(BUYER_ID, BUYER_ID);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canStartDialogWith_shouldDeny_whenFirstParticipantBlockedSecond() {
        // Arrange
        when(blocks.findByBlockedByUserIdAndBlockedUserId(BUYER_ID, SELLER_ID)).thenReturn(Optional.of(new BlockedUser()));

        // Act
        boolean result = authorization.canStartDialogWith(BUYER_ID, SELLER_ID);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canStartDialogWith_shouldDeny_whenSecondParticipantBlockedFirst() {
        // Arrange
        when(blocks.findByBlockedByUserIdAndBlockedUserId(BUYER_ID, SELLER_ID)).thenReturn(Optional.empty());
        when(blocks.findByBlockedByUserIdAndBlockedUserId(SELLER_ID, BUYER_ID)).thenReturn(Optional.of(new BlockedUser()));

        // Act
        boolean result = authorization.canStartDialogWith(BUYER_ID, SELLER_ID);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadMessage_shouldAllow_whenMessageBelongsToReadableDialog() {
        // Arrange
        Dialog dialog = new Dialog();
        dialog.setDialogId(RESOURCE_ID);
        dialog.setBuyer(user(BUYER_ID, RoleType.USER));
        Message message = new Message();
        message.setDialog(dialog);
        when(messageDao.find(RESOURCE_ID)).thenReturn(message);
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canReadMessage(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadMessagesInDialog_shouldDelegateToDialogAccessCheck() {
        // Arrange
        Dialog dialog = new Dialog();
        dialog.setBuyer(user(BUYER_ID, RoleType.USER));
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canReadMessagesInDialog(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canSendMessage_shouldAllow_whenActorIsUnblockedDialogParticipant() {
        // Arrange
        Dialog dialog = listingDialog(user(BUYER_ID, RoleType.USER), user(SELLER_ID, RoleType.USER));
        when(dialogDao.find(RESOURCE_ID)).thenReturn(dialog);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));
        when(blocks.findByBlockedByUserIdAndBlockedUserId(BUYER_ID, SELLER_ID)).thenReturn(Optional.empty());
        when(blocks.findByBlockedByUserIdAndBlockedUserId(SELLER_ID, BUYER_ID)).thenReturn(Optional.empty());

        // Act
        boolean result = authorization.canSendMessage(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canSendMessage_shouldDeny_whenEitherParticipantBlockedTheOther() {
        // Arrange
        when(dialogDao.find(RESOURCE_ID)).thenReturn(listingDialog(user(BUYER_ID, RoleType.USER), user(SELLER_ID, RoleType.USER)));
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));
        when(blocks.findByBlockedByUserIdAndBlockedUserId(BUYER_ID, SELLER_ID)).thenReturn(Optional.of(new BlockedUser()));

        // Act
        boolean result = authorization.canSendMessage(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canEditMessage_shouldAllow_whenActorIsSenderAndMessageIsWithinPolicy() {
        // Arrange
        Message message = new Message();
        message.setSender(user(BUYER_ID, RoleType.USER));
        message.setDialog(listingDialog(user(BUYER_ID, RoleType.USER), user(SELLER_ID, RoleType.USER)));
        when(messageDao.find(RESOURCE_ID)).thenReturn(message);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));
        when(blocks.findByBlockedByUserIdAndBlockedUserId(BUYER_ID, SELLER_ID)).thenReturn(Optional.empty());
        when(blocks.findByBlockedByUserIdAndBlockedUserId(SELLER_ID, BUYER_ID)).thenReturn(Optional.empty());

        // Act
        boolean result = authorization.canEditMessage(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canEditMessage_shouldDeny_whenActorIsNotSender() {
        // Arrange
        Message message = new Message();
        message.setSender(user(SELLER_ID, RoleType.USER));
        when(messageDao.find(RESOURCE_ID)).thenReturn(message);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canEditMessage(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canDeleteMessage_shouldAllow_whenActorIsSenderAndNotDeleted() {
        // Arrange
        Message message = new Message();
        message.setSender(user(BUYER_ID, RoleType.USER));
        message.setDialog(listingDialog(user(BUYER_ID, RoleType.USER), user(SELLER_ID, RoleType.USER)));
        when(messageDao.find(RESOURCE_ID)).thenReturn(message);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));
        when(blocks.findByBlockedByUserIdAndBlockedUserId(BUYER_ID, SELLER_ID)).thenReturn(Optional.empty());
        when(blocks.findByBlockedByUserIdAndBlockedUserId(SELLER_ID, BUYER_ID)).thenReturn(Optional.empty());

        // Act
        boolean result = authorization.canDeleteMessage(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canDeleteMessage_shouldDeny_whenActorIsNotSender() {
        // Arrange
        Message message = new Message();
        message.setSender(user(SELLER_ID, RoleType.USER));
        when(messageDao.find(RESOURCE_ID)).thenReturn(message);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canDeleteMessage(RESOURCE_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadFavorites_shouldAllow_whenViewerIsStaff() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.MODERATOR)));

        // Act
        boolean result = authorization.canReadFavorites(SELLER_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canReadFavorites_shouldDeny_whenViewerIsAnotherRegularUser() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canReadFavorites(SELLER_ID, BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void canDeleteFavorite_shouldAllow_whenViewerOwnsFavorites() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.USER)));

        // Act
        boolean result = authorization.canDeleteFavorite(BUYER_ID, BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isStaff_shouldReturnTrue_whenActiveUserIsAdmin() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.ADMIN)));

        // Act
        boolean result = authorization.isStaff(BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isStaff_shouldReturnFalse_whenUserIsBlocked() {
        // Arrange
        User moderator = user(BUYER_ID, RoleType.MODERATOR);
        moderator.setBlocked(true);
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(moderator));

        // Act
        boolean result = authorization.isStaff(BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isAdmin_shouldReturnTrue_whenUserRoleIsAdmin() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(user(BUYER_ID, RoleType.ADMIN)));

        // Act
        boolean result = authorization.isAdmin(BUYER_EMAIL);

        // Assert
        assertTrue(result);
    }

    //Проверяет: проверка условия или подсчёт при отсутствии записи, ожидается 404.
    @Test
    void isAdmin_shouldReturnFalse_whenUserDoesNotExist() {
        // Arrange
        when(users.findByEmail(BUYER_EMAIL)).thenReturn(Optional.empty());

        // Act
        boolean result = authorization.isAdmin(BUYER_EMAIL);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isPublicListing_shouldReturnTrue_whenListingAndSellerAreActive() {
        // Arrange
        Listing listing = listing(user(SELLER_ID, RoleType.USER), ListingStatusType.ACTIVE);

        // Act
        boolean result = authorization.isPublicListing(listing);

        // Assert
        assertTrue(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isPublicListing_shouldReturnFalse_whenListingIsDraft() {
        // Arrange
        Listing listing = listing(user(SELLER_ID, RoleType.USER), ListingStatusType.DRAFT);

        // Act
        boolean result = authorization.isPublicListing(listing);

        // Assert
        assertFalse(result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @Test
    void isPublicListing_shouldReturnFalse_whenSellerIsBlocked() {
        // Arrange
        User seller = user(SELLER_ID, RoleType.USER);
        seller.setBlocked(true);

        // Act
        boolean result = authorization.isPublicListing(listing(seller, ListingStatusType.ACTIVE));

        // Assert
        assertFalse(result);
    }

    private static User user(UUID id, RoleType role) {
        User user = new User();
        user.setUserId(id);
        user.setEmail(BUYER_EMAIL);
        user.setRole(role);
        return user;
    }

    private static Listing listing(User seller, ListingStatusType status) {
        Listing listing = new Listing();
        listing.setListingId(LISTING_ID);
        listing.setSeller(seller);
        listing.setStatus(status);
        return listing;
    }

    private static ListingImage image(Listing listing) {
        ListingImage image = new ListingImage();
        image.setImageId(RESOURCE_ID);
        image.setListing(listing);
        return image;
    }

    private static Dialog listingDialog(User buyer, User seller) {
        Dialog dialog = new Dialog();
        dialog.setBuyer(buyer);
        dialog.setListing(listing(seller, ListingStatusType.ACTIVE));
        return dialog;
    }
}
