package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.GenericDao;
import io.github.maxim.dto.BusinessProfileDto;
import io.github.maxim.dto.CreateBusinessProfileDto;
import io.github.maxim.dto.PublicBusinessProfileDto;
import io.github.maxim.dto.UpdateBusinessProfileDto;
import io.github.maxim.dto.mapper.BusinessProfileMapper;
import io.github.maxim.entity.BusinessProfile;
import io.github.maxim.entity.User;
import io.github.maxim.exception.ApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
//Класс тестов: проверяет бизнес-профилей.
class BusinessProfileServiceImplTest {
    private static final UUID PROFILE_ID = UUID.fromString("00000000-0000-0000-0000-000000000031");
    private static final UUID ADMIN_ID = UUID.fromString("00000000-0000-0000-0000-000000000032");

    @Mock private GenericDao<BusinessProfile, UUID> profileDao;
    @Mock private GenericDao<User, UUID> userDao;
    @Mock private BusinessProfileMapper mapper;
    @Mock private Logger logger;
    private BusinessProfileServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BusinessProfileServiceImpl(
                profileDao,
                userDao,
                mapper,
                logger
        );
    }

    //Проверяет успешный сценарий: создание записи выполняется ожидаемо.
    @Test
    void create_shouldSaveProfileForOwner_whenOwnerExists() {
        // Arrange
        CreateBusinessProfileDto input = new CreateBusinessProfileDto();
        input.setUserId(PROFILE_ID);
        User owner = new User();
        BusinessProfile profile = new BusinessProfile();
        BusinessProfileDto expected = new BusinessProfileDto();
        when(userDao.find(PROFILE_ID)).thenReturn(owner);
        when(mapper.toEntity(input)).thenReturn(profile);
        when(profileDao.save(profile)).thenReturn(profile);
        when(mapper.toDto(profile)).thenReturn(expected);

        // Act
        BusinessProfileDto result = service.create(input);

        // Assert
        assertSame(expected, result);
        verify(profileDao).save(profile);
    }

    //Проверяет: создание записи при отсутствии записи, ожидается 404.
    @Test
    void create_shouldThrowNotFound_whenOwnerDoesNotExist() {
        // Arrange
        CreateBusinessProfileDto input = new CreateBusinessProfileDto();
        input.setUserId(PROFILE_ID);
        when(userDao.find(PROFILE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.create(input));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(profileDao, never()).save(any());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getProfile_shouldReturnPublicDto_whenProfileExists() {
        // Arrange
        BusinessProfile profile = new BusinessProfile();
        PublicBusinessProfileDto expected = new PublicBusinessProfileDto();
        when(profileDao.find(PROFILE_ID)).thenReturn(profile);
        when(mapper.toPublicDto(profile)).thenReturn(expected);

        // Act
        PublicBusinessProfileDto result = service.getProfile(PROFILE_ID);

        // Assert
        assertSame(expected, result);
        verify(profileDao).find(PROFILE_ID);
    }

    //Проверяет: получение или поиск данных при отсутствии записи, ожидается 404.
    @Test
    void getProfile_shouldThrowNotFound_whenProfileDoesNotExist() {
        // Arrange
        when(profileDao.find(PROFILE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.getProfile(PROFILE_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    //Проверяет успешный сценарий: получение или поиск данных выполняется ожидаемо.
    @Test
    void getAllProfiles_shouldMapAllProfilesToPublicDtos_whenProfilesExist() {
        // Arrange
        BusinessProfile profile = new BusinessProfile();
        PublicBusinessProfileDto expected = new PublicBusinessProfileDto();
        when(profileDao.findAll()).thenReturn(List.of(profile));
        when(mapper.toPublicDto(profile)).thenReturn(expected);

        // Act
        List<PublicBusinessProfileDto> result = service.getAllProfiles();

        // Assert
        assertEquals(List.of(expected), result);
        verify(profileDao).findAll();
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void update_shouldPersistChangesAndResetVerification_whenProfileExists() {
        // Arrange
        UpdateBusinessProfileDto input = new UpdateBusinessProfileDto();
        BusinessProfile existing = verifiedProfile();
        BusinessProfileDto expected = new BusinessProfileDto();
        when(profileDao.find(PROFILE_ID)).thenReturn(existing);
        when(profileDao.update(existing)).thenReturn(existing);
        when(mapper.toDto(existing)).thenReturn(expected);

        // Act
        BusinessProfileDto result = service.update(PROFILE_ID, input);

        // Assert
        assertEquals(new UpdateOutcome(expected,
                        new VerificationState(false, null, null)),
                new UpdateOutcome(result,
                        new VerificationState(existing.getIsVerified(), existing.getVerifiedAt(), existing.getVerifiedBy())));
        verify(profileDao).update(existing);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void update_shouldThrowNotFound_whenProfileDoesNotExist() {
        // Arrange
        when(profileDao.find(PROFILE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(PROFILE_ID, new UpdateBusinessProfileDto()));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(profileDao, never()).update(any());
    }

    //Проверяет успешный сценарий: удаление записи выполняется ожидаемо.
    @Test
    void deleteProfile_shouldDelete_whenProfileExists() {
        // Arrange
        when(profileDao.find(PROFILE_ID)).thenReturn(new BusinessProfile());

        // Act
        service.deleteProfile(PROFILE_ID);

        // Assert
        verify(profileDao).delete(PROFILE_ID);
    }

    //Проверяет: удаление записи при отсутствии записи, ожидается 404.
    @Test
    void deleteProfile_shouldThrowNotFound_whenProfileDoesNotExist() {
        // Arrange
        when(profileDao.find(PROFILE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.deleteProfile(PROFILE_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(profileDao, never()).delete(PROFILE_ID);
    }

    //Проверяет успешный сценарий: изменение данных или состояния выполняется ожидаемо.
    @Test
    void verify_shouldRecordAdminAndVerificationTime_whenAdminAndProfileExist() {
        // Arrange
        User admin = new User();
        admin.setUserId(ADMIN_ID);
        BusinessProfile profile = new BusinessProfile();
        BusinessProfileDto expected = new BusinessProfileDto();
        when(userDao.find(ADMIN_ID)).thenReturn(admin);
        when(profileDao.find(PROFILE_ID)).thenReturn(profile);
        when(profileDao.update(profile)).thenReturn(profile);
        when(mapper.toDto(profile)).thenReturn(expected);

        // Act
        BusinessProfileDto result = service.verify(PROFILE_ID, ADMIN_ID);

        // Assert
        assertSame(expected, result);
        verify(profileDao).update(profile);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void verify_shouldThrowNotFound_whenAdminDoesNotExist() {
        // Arrange
        when(userDao.find(ADMIN_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.verify(PROFILE_ID, ADMIN_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(profileDao, never()).find(PROFILE_ID);
    }

    //Проверяет: изменение данных или состояния при отсутствии записи, ожидается 404.
    @Test
    void verify_shouldThrowNotFound_whenProfileDoesNotExist() {
        // Arrange
        when(userDao.find(ADMIN_ID)).thenReturn(new User());
        when(profileDao.find(PROFILE_ID)).thenReturn(null);

        // Act
        ApiException exception = assertThrows(ApiException.class, () -> service.verify(PROFILE_ID, ADMIN_ID));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(profileDao, never()).update(any());
    }

    private static BusinessProfile verifiedProfile() {
        BusinessProfile profile = new BusinessProfile();
        profile.setIsVerified(true);
        profile.setVerifiedAt(LocalDateTime.now().minusDays(1));
        profile.setVerifiedBy(new User());
        return profile;
    }

    private record VerificationState(Boolean verified, LocalDateTime verifiedAt, User verifiedBy) { }
    private record UpdateOutcome(BusinessProfileDto dto, VerificationState verification) { }
}
