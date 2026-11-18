package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.PageResponse;
import io.github.maxim.dto.mapper.DialogMapper;
import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.exception.ApiException;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.security.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
//Класс тестов: проверяет диалогов.
class DialogServiceImplTest {
    private static final String BUYER_EMAIL = "ivan@example.com";
    private static final UUID BUYER_ID = UUID.fromString("00000000-0000-0000-0000-000000000041");
    private static final UUID LISTING_ID = UUID.fromString("00000000-0000-0000-0000-000000000042");
    private static final UUID DIALOG_ID = UUID.fromString("00000000-0000-0000-0000-000000000043");

    @Mock private DialogRepository dialogRepository;
    @Mock private GenericDao<Dialog, UUID> dialogDao;
    @Mock private GenericDao<Listing, UUID> listingDao;
    @Mock private DialogMapper mapper;
    @Mock private UserRepository userRepository;
    @Mock private Logger logger;
    @Mock private AuthorizationService authorization;
    private DialogServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DialogServiceImpl(
                dialogRepository,
                dialogDao,
                listingDao,
                mapper,
                userRepository,
                logger,
                authorization
        );
    }

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldSaveListingDialog_whenAuthorizationAllowsAndNoDialogExists() {
        // Arrange
        User buyer = buyer();
        Listing listing = listing();
        Dialog saved = new Dialog();
        saved.setDialogId(DIALOG_ID);
        DialogDto expected = new DialogDto();
        CreateDialogDto input = dialogRequest(LISTING_ID);
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer));
        when(listingDao.find(LISTING_ID)).thenReturn(listing);
        when(authorization.canCreateDialog(BUYER_ID, LISTING_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogRepository.findByListingIdAndBuyerId(LISTING_ID, BUYER_ID)).thenReturn(Optional.empty());
        when(dialogDao.save(any(Dialog.class))).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(expected);

        // Act
        DialogDto result = service.create(input, BUYER_EMAIL);

        // Assert
        assertSame(expected, result);
        verify(dialogDao).save(any(Dialog.class));
    }

    //Проверяет: создание записи запрещено без соответствующих прав.
    @Test
    void create_shouldThrowForbidden_whenAuthorizationDeniesListingDialog() {
        // Arrange
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer()));
        when(listingDao.find(LISTING_ID)).thenReturn(listing());
        when(authorization.canCreateDialog(BUYER_ID, LISTING_ID, BUYER_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(dialogRequest(LISTING_ID), BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(dialogRepository, never()).findByListingIdAndBuyerId(any(), any());
        verify(dialogDao, never()).save(any());
    }

    //Проверяет: создание записи при конфликте или повторной записи.
    @Test
    void create_shouldReturnExistingDialog_whenSameListingDialogAlreadyExists() {
        // Arrange
        User buyer = buyer();
        Dialog existing = new Dialog();
        DialogDto expected = new DialogDto();
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer));
        when(listingDao.find(LISTING_ID)).thenReturn(listing());
        when(authorization.canCreateDialog(BUYER_ID, LISTING_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogRepository.findByListingIdAndBuyerId(LISTING_ID, BUYER_ID)).thenReturn(Optional.of(existing));
        when(mapper.toDto(existing)).thenReturn(expected);

        // Act
        DialogDto result = service.create(dialogRequest(LISTING_ID), BUYER_EMAIL);

        // Assert
        assertSame(expected, result);
        verify(dialogDao, never()).save(any());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenBuyerDoesNotExist() {
        // Arrange
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.empty());
        when(userRepository.findByEmailIncludingDeleted(BUYER_EMAIL)).thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(dialogRequest(null), BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenListingDoesNotExist() {
        // Arrange
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer()));
        when(listingDao.find(LISTING_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(dialogRequest(LISTING_ID), BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(authorization, never()).canCreateDialog(any(), any(), any());
    }

    //Проверяет: создание записи повторно использует существующую запись.
    @Test
    void create_shouldSaveSupportDialog_whenNoExistingSupportDialogExists() {
        // Arrange
        User buyer = buyer();
        Dialog saved = new Dialog();
        DialogDto expected = new DialogDto();
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer));
        when(dialogRepository.findSupportDialogByBuyerId(BUYER_ID)).thenReturn(Optional.empty());
        when(dialogDao.save(any(Dialog.class))).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(expected);

        // Act
        DialogDto result = service.create(dialogRequest(null), BUYER_EMAIL);

        // Assert
        assertSame(expected, result);
        verify(dialogRepository).findSupportDialogByBuyerId(BUYER_ID);
        verify(dialogDao).save(any(Dialog.class));
    }

    //Проверяет: создание записи при конфликте или повторной записи.
    @Test
    void create_shouldReturnExistingSupportDialog_whenOneAlreadyExists() {
        // Arrange
        User buyer = buyer();
        Dialog existing = new Dialog();
        DialogDto expected = new DialogDto();
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer));
        when(dialogRepository.findSupportDialogByBuyerId(BUYER_ID)).thenReturn(Optional.of(existing));
        when(mapper.toDto(existing)).thenReturn(expected);

        // Act
        DialogDto result = service.create(dialogRequest(null), BUYER_EMAIL);

        // Assert
        assertSame(expected, result);
        verify(dialogDao, never()).save(any());
    }

    //Проверяет: создание записи запрещено без соответствующих прав.
    @Test
    void create_shouldThrowForbidden_whenDeletedBuyerRequestsSupportDialog() {
        // Arrange
        User buyer = buyer();
        buyer.setDeletedAt(java.time.LocalDateTime.now());
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(buyer));

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(dialogRequest(null), BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(dialogDao, never()).save(any());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getDialog_shouldReturnDialog_whenAuthorizationAllowsAndDialogExists() {
        // Arrange
        Dialog dialog = new Dialog();
        DialogDto expected = new DialogDto();
        when(authorization.canReadDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(dialog);
        when(mapper.toDto(dialog)).thenReturn(expected);

        // Act
        DialogDto result = service.getDialog(DIALOG_ID, BUYER_EMAIL);

        // Assert
        assertSame(expected, result);
        verify(dialogDao).find(DIALOG_ID);
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void getDialog_shouldThrowForbidden_whenAuthorizationDeniesRead() {
        // Arrange
        when(authorization.canReadDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getDialog(DIALOG_ID, BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(dialogDao, never()).find(DIALOG_ID);
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getDialog_shouldThrowNotFound_whenAuthorizedDialogIsMissing() {
        // Arrange
        when(authorization.canReadDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getDialog(DIALOG_ID, BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllSupportDialogs_shouldReturnPage_whenActorIsStaff() {
        // Arrange
        Dialog dialog = new Dialog();
        DialogDto expected = new DialogDto();
        when(authorization.isStaff(BUYER_EMAIL)).thenReturn(true);
        when(dialogRepository.findAllSupportDialogs(20, 10)).thenReturn(List.of(dialog));
        when(dialogRepository.countAllSupportDialogs()).thenReturn(1L);
        when(mapper.toDto(dialog)).thenReturn(expected);

        // Act
        PageResponse<DialogDto> result = service.getAllSupportDialogs(BUYER_EMAIL, 2, 10);

        // Assert
        assertEquals(List.of(expected), result.getContent());
        verify(dialogRepository).findAllSupportDialogs(20, 10);
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void getAllSupportDialogs_shouldThrowForbidden_whenActorIsNotStaff() {
        // Arrange
        when(authorization.isStaff(BUYER_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.getAllSupportDialogs(BUYER_EMAIL, 0, 10));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(dialogRepository, never()).findAllSupportDialogs(any(Integer.class), any(Integer.class));
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getDialogsForUser_shouldReturnPage_whenActorRequestsOwnDialogs() {
        // Arrange
        Dialog dialog = new Dialog();
        DialogDto expected = new DialogDto();
        when(authorization.isCurrentUser(BUYER_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogRepository.findAccessibleByUserId(BUYER_ID, 0, 10)).thenReturn(List.of(dialog));
        when(dialogRepository.countAccessibleByUserId(BUYER_ID)).thenReturn(1L);
        when(mapper.toDto(dialog)).thenReturn(expected);

        // Act
        PageResponse<DialogDto> result = service.getDialogsForUser(BUYER_ID, BUYER_EMAIL, 0, 10);

        // Assert
        assertEquals(List.of(expected), result.getContent());
        verify(dialogRepository).findAccessibleByUserId(BUYER_ID, 0, 10);
    }

    //Проверяет: получение или поиск данных запрещено без соответствующих прав.
    @Test
    void getDialogsForUser_shouldThrowForbidden_whenActorRequestsAnotherUsersDialogs() {
        // Arrange
        when(authorization.isCurrentUser(BUYER_ID, BUYER_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.getDialogsForUser(BUYER_ID, BUYER_EMAIL, 0, 10));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(dialogRepository, never()).findAccessibleByUserId(any(), any(Integer.class), any(Integer.class));
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldAssignStaffMember_whenSupportDialogCanBeClaimed() {
        // Arrange
        Dialog dialog = new Dialog();
        User admin = buyer();
        DialogDto expected = new DialogDto();
        when(authorization.canClaimSupportDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(dialog);
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(admin));
        when(dialogDao.update(dialog)).thenReturn(dialog);
        when(mapper.toDto(dialog)).thenReturn(expected);

        // Act
        DialogDto result = service.update(DIALOG_ID, BUYER_EMAIL);

        // Assert
        assertSame(expected, result);
        verify(dialogDao).update(dialog);
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void update_shouldThrowForbidden_whenSupportDialogCannotBeClaimed() {
        // Arrange
        when(authorization.canClaimSupportDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.update(DIALOG_ID, BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(dialogDao, never()).find(DIALOG_ID);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void update_shouldThrowNotFound_whenAuthorizedDialogDoesNotExist() {
        // Arrange
        when(authorization.canClaimSupportDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.update(DIALOG_ID, BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void update_shouldThrowNotFound_whenStaffUserCannotBeLoaded() {
        // Arrange
        when(authorization.canClaimSupportDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(new Dialog());
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.empty());

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.update(DIALOG_ID, BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void claim_shouldAssignStaffMember_whenAuthorizationAllowsClaim() {
        // Arrange
        Dialog dialog = new Dialog();
        User staff = buyer();
        DialogDto expected = new DialogDto();
        when(authorization.canClaimSupportDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(dialog);
        when(userRepository.findByEmail(BUYER_EMAIL)).thenReturn(Optional.of(staff));
        when(dialogDao.update(dialog)).thenReturn(dialog);
        when(mapper.toDto(dialog)).thenReturn(expected);

        // Act
        DialogDto result = service.claim(DIALOG_ID, BUYER_EMAIL);

        // Assert
        assertSame(expected, result);
        verify(dialogDao).update(dialog);
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void claim_shouldThrowForbidden_whenAuthorizationDeniesClaim() {
        // Arrange
        when(authorization.canClaimSupportDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.claim(DIALOG_ID, BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(dialogDao, never()).find(DIALOG_ID);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void claim_shouldThrowNotFound_whenAuthorizedDialogDoesNotExist() {
        // Arrange
        when(authorization.canClaimSupportDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.claim(DIALOG_ID, BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void release_shouldClearAssignment_whenAuthorizationAllowsRelease() {
        // Arrange
        Dialog dialog = new Dialog();
        dialog.setAssignedAdmin(buyer());
        when(authorization.canReleaseSupportDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(dialog);
        when(dialogDao.update(dialog)).thenReturn(dialog);

        // Act
        service.release(DIALOG_ID, BUYER_EMAIL);

        // Assert
        assertEquals(null, dialog.getAssignedAdmin());
        verify(dialogDao).update(dialog);
    }

    //Проверяет: изменение данных или состояния запрещено без соответствующих прав.
    @Test
    void release_shouldThrowForbidden_whenAuthorizationDeniesRelease() {
        // Arrange
        when(authorization.canReleaseSupportDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(false);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.release(DIALOG_ID, BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(dialogDao, never()).find(DIALOG_ID);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void release_shouldThrowNotFound_whenAuthorizedDialogDoesNotExist() {
        // Arrange
        when(authorization.canReleaseSupportDialog(DIALOG_ID, BUYER_EMAIL)).thenReturn(true);
        when(dialogDao.find(DIALOG_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.release(DIALOG_ID, BUYER_EMAIL));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    private static User buyer() {
        User buyer = new User();
        buyer.setUserId(BUYER_ID);
        buyer.setEmail(BUYER_EMAIL);
        return buyer;
    }

    private static Listing listing() {
        Listing listing = new Listing();
        listing.setListingId(LISTING_ID);
        return listing;
    }

    private static CreateDialogDto dialogRequest(UUID listingId) {
        return new CreateDialogDto(listingId, BUYER_ID, null);
    }
}
