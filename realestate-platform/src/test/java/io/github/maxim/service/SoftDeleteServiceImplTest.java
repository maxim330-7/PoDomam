package io.github.maxim.service;

import io.github.maxim.dto.UserModerationLogDto;
import io.github.maxim.entity.User;
import io.github.maxim.enums.RoleType;
import io.github.maxim.enums.UserEventType;
import io.github.maxim.repository.SoftDeleteRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.serviceimpl.SoftDeleteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SoftDeleteServiceImplTest {
    @Mock private SoftDeleteRepository repository;
    @Mock private UserRepository userRepository;
    @Mock private Logger logger;
    @Mock private UserModerationLogService moderationLogService;

    private SoftDeleteServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new SoftDeleteServiceImpl(repository, userRepository, logger, moderationLogService, 30);
    }

    @Test
    void deleteUser_marksUserAndHidesOnlyActiveListings() {
        when(repository.softDeleteUser(eq(io.github.maxim.TestIds.id(5)), any(LocalDateTime.class))).thenReturn(1);
        when(repository.hideActiveListingsBySeller(io.github.maxim.TestIds.id(5))).thenReturn(2);

        service.deleteUser(io.github.maxim.TestIds.id(5), io.github.maxim.TestIds.id(9));

        verify(repository).softDeleteUser(eq(io.github.maxim.TestIds.id(5)), any(LocalDateTime.class));
        verify(repository).hideActiveListingsBySeller(io.github.maxim.TestIds.id(5));
        ArgumentCaptor<UserModerationLogDto> log = ArgumentCaptor.forClass(UserModerationLogDto.class);
        verify(moderationLogService).create(log.capture());
        assertEquals(io.github.maxim.TestIds.id(5), log.getValue().getTargetUser());
        assertEquals(io.github.maxim.TestIds.id(9), log.getValue().getPerformedBy());
        assertEquals(UserEventType.DELETED, log.getValue().getEventType());
    }

    @Test
    void deleteUser_throwsWhenRepositoryDidNotUpdateAnAccount() {
        when(repository.softDeleteUser(eq(io.github.maxim.TestIds.id(5)), any(LocalDateTime.class))).thenReturn(0);
        assertThrows(java.util.NoSuchElementException.class, () -> service.deleteUser(io.github.maxim.TestIds.id(5), io.github.maxim.TestIds.id(9)));
        verify(repository, never()).hideActiveListingsBySeller(io.github.maxim.TestIds.id(5));
        verify(moderationLogService, never()).create(any());
    }

    @Test
    void deleteListing_storesSoftDeleteTimestamp() {
        when(repository.softDeleteListing(eq(io.github.maxim.TestIds.id(12)), any(LocalDateTime.class))).thenReturn(1);
        service.deleteListing(io.github.maxim.TestIds.id(12));
        verify(repository).softDeleteListing(eq(io.github.maxim.TestIds.id(12)), any(LocalDateTime.class));
    }

    @Test
    void restoreUser_restoresAccountButLeavesListingsHiddenAndLogsRestoration() {
        LocalDateTime deletedAt = LocalDateTime.now().minusDays(10);
        when(repository.findUserDeletedAt(io.github.maxim.TestIds.id(5))).thenReturn(Optional.of(deletedAt));
        when(repository.restoreUser(io.github.maxim.TestIds.id(5), deletedAt)).thenReturn(1);

        service.restoreUser(io.github.maxim.TestIds.id(5), io.github.maxim.TestIds.id(9));

        verify(repository).restoreUser(io.github.maxim.TestIds.id(5), deletedAt);
        ArgumentCaptor<UserModerationLogDto> log = ArgumentCaptor.forClass(UserModerationLogDto.class);
        verify(moderationLogService).create(log.capture());
        assertEquals(UserEventType.RESTORED, log.getValue().getEventType());
        verify(repository, never()).hideActiveListingsBySeller(io.github.maxim.TestIds.id(5));
    }

    @Test
    void restoreUser_refusesAfterRetentionPeriod() {
        when(repository.findUserDeletedAt(io.github.maxim.TestIds.id(5))).thenReturn(Optional.of(LocalDateTime.now().minusDays(31)));
        assertThrows(java.util.NoSuchElementException.class, () -> service.restoreUser(io.github.maxim.TestIds.id(5), io.github.maxim.TestIds.id(9)));
        verify(repository, never()).restoreUser(any(), any());
        verify(moderationLogService, never()).create(any());
    }

    @Test
    void restoreListing_allowsOwnerAndUsesRepositoryRestore() {
        LocalDateTime deletedAt = LocalDateTime.now().minusDays(10);
        when(repository.findDeletedListing(io.github.maxim.TestIds.id(12)))
                .thenReturn(Optional.of(new SoftDeleteRepository.DeletedListing(io.github.maxim.TestIds.id(5), deletedAt)));
        User owner = new User();
        owner.setUserId(io.github.maxim.TestIds.id(5));
        owner.setRole(RoleType.USER);
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(repository.restoreListing(io.github.maxim.TestIds.id(12))).thenReturn(1);

        service.restoreListing(io.github.maxim.TestIds.id(12), "owner@example.com");

        verify(repository).restoreListing(io.github.maxim.TestIds.id(12));
    }

    @Test
    void restoreListing_deniesAnotherUsersListing() {
        when(repository.findDeletedListing(io.github.maxim.TestIds.id(12))).thenReturn(Optional.of(
                new SoftDeleteRepository.DeletedListing(io.github.maxim.TestIds.id(5), LocalDateTime.now().minusDays(1))));
        User other = new User();
        other.setUserId(io.github.maxim.TestIds.id(6));
        other.setRole(RoleType.USER);
        when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(other));

        assertThrows(AccessDeniedException.class, () -> service.restoreListing(io.github.maxim.TestIds.id(12), "other@example.com"));
        verify(repository, never()).restoreListing(io.github.maxim.TestIds.id(12));
    }

    @Test
    void purgeExpired_passesThirtyDayCutoffToBothRepositoryMethods() {
        when(repository.purgeUsersDeletedBefore(any(LocalDateTime.class))).thenReturn(1);
        when(repository.purgeListingsDeletedBefore(any(LocalDateTime.class))).thenReturn(2);

        service.purgeExpired();

        ArgumentCaptor<LocalDateTime> usersCutoff = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> listingsCutoff = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(repository).purgeUsersDeletedBefore(usersCutoff.capture());
        verify(repository).purgeListingsDeletedBefore(listingsCutoff.capture());
        assertEquals(usersCutoff.getValue(), listingsCutoff.getValue());
        assertEquals(0, usersCutoff.getValue().getNano());
    }
}
