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
        when(repository.softDeleteUser(eq(5L), any(LocalDateTime.class))).thenReturn(1);
        when(repository.hideActiveListingsBySeller(5L)).thenReturn(2);

        service.deleteUser(5L, 9L);

        verify(repository).softDeleteUser(eq(5L), any(LocalDateTime.class));
        verify(repository).hideActiveListingsBySeller(5L);
        ArgumentCaptor<UserModerationLogDto> log = ArgumentCaptor.forClass(UserModerationLogDto.class);
        verify(moderationLogService).create(log.capture());
        assertEquals(5L, log.getValue().getTargetUser());
        assertEquals(9L, log.getValue().getPerformedBy());
        assertEquals(UserEventType.DELETED, log.getValue().getEventType());
    }

    @Test
    void deleteUser_throwsWhenRepositoryDidNotUpdateAnAccount() {
        when(repository.softDeleteUser(eq(5L), any(LocalDateTime.class))).thenReturn(0);
        assertThrows(java.util.NoSuchElementException.class, () -> service.deleteUser(5L, 9L));
        verify(repository, never()).hideActiveListingsBySeller(5L);
        verify(moderationLogService, never()).create(any());
    }

    @Test
    void deleteListing_storesSoftDeleteTimestamp() {
        when(repository.softDeleteListing(eq(12L), any(LocalDateTime.class))).thenReturn(1);
        service.deleteListing(12L);
        verify(repository).softDeleteListing(eq(12L), any(LocalDateTime.class));
    }

    @Test
    void restoreUser_restoresAccountButLeavesListingsHiddenAndLogsRestoration() {
        LocalDateTime deletedAt = LocalDateTime.now().minusDays(10);
        when(repository.findUserDeletedAt(5L)).thenReturn(Optional.of(deletedAt));
        when(repository.restoreUser(5L, deletedAt)).thenReturn(1);

        service.restoreUser(5L, 9L);

        verify(repository).restoreUser(5L, deletedAt);
        ArgumentCaptor<UserModerationLogDto> log = ArgumentCaptor.forClass(UserModerationLogDto.class);
        verify(moderationLogService).create(log.capture());
        assertEquals(UserEventType.RESTORED, log.getValue().getEventType());
        verify(repository, never()).hideActiveListingsBySeller(5L);
    }

    @Test
    void restoreUser_refusesAfterRetentionPeriod() {
        when(repository.findUserDeletedAt(5L)).thenReturn(Optional.of(LocalDateTime.now().minusDays(31)));
        assertThrows(java.util.NoSuchElementException.class, () -> service.restoreUser(5L, 9L));
        verify(repository, never()).restoreUser(any(), any());
        verify(moderationLogService, never()).create(any());
    }

    @Test
    void restoreListing_allowsOwnerAndUsesRepositoryRestore() {
        LocalDateTime deletedAt = LocalDateTime.now().minusDays(10);
        when(repository.findDeletedListing(12L))
                .thenReturn(Optional.of(new SoftDeleteRepository.DeletedListing(5L, deletedAt)));
        User owner = new User();
        owner.setUserId(5L);
        owner.setRole(RoleType.USER);
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(repository.restoreListing(12L)).thenReturn(1);

        service.restoreListing(12L, "owner@example.com");

        verify(repository).restoreListing(12L);
    }

    @Test
    void restoreListing_deniesAnotherUsersListing() {
        when(repository.findDeletedListing(12L)).thenReturn(Optional.of(
                new SoftDeleteRepository.DeletedListing(5L, LocalDateTime.now().minusDays(1))));
        User other = new User();
        other.setUserId(6L);
        other.setRole(RoleType.USER);
        when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(other));

        assertThrows(AccessDeniedException.class, () -> service.restoreListing(12L, "other@example.com"));
        verify(repository, never()).restoreListing(12L);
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
