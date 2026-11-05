package io.github.maxim.service;

import io.github.maxim.dto.ChangeListingStatusDto;
import io.github.maxim.dto.ListingDto;
import io.github.maxim.dto.mapper.ListingMapper;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.repository.BuildingRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatsRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.service.serviceimpl.ListingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingServiceImplStatusTest {

    @Mock ListingRepository dao;
    @Mock ListingMapper mapping;
    @Mock ListingStatsRepository stats;
    @Mock ListingStatusHistoryRepository history;
    @Mock UserRepository users;
    @Mock BuildingRepository buildings;
    @Mock Logger logger;
    @Spy ListingStatusPolicy policy = new ListingStatusPolicy();
    @InjectMocks ListingServiceImpl service;

    private User user(long id, String email, RoleType role) {
        User u = new User();
        u.setUserId(id);
        u.setEmail(email);
        u.setRole(role);
        return u;
    }

    private Listing listing(ListingStatusType status, User seller) {
        Listing l = new Listing();
        l.setListingId(io.github.maxim.TestIds.id(10));
        l.setStatus(status);
        l.setSeller(seller);
        return l;
    }

    private ChangeListingStatusDto request(ListingStatusType status, String comment) {
        return new ChangeListingStatusDto(status, comment);
    }

    @Test
    void ownerSubmitsDraft_statusChangedAndHistorySaved() {
        User owner = user(io.github.maxim.TestIds.id(1), "o@t.com", RoleType.USER);
        Listing l = listing(ListingStatusType.DRAFT, owner);
        when(dao.findById(io.github.maxim.TestIds.id(10))).thenReturn(Optional.of(l));
        when(users.findByEmail("o@t.com")).thenReturn(Optional.of(owner));
        when(dao.save(l)).thenReturn(l);
        when(mapping.toDto(l)).thenReturn(new ListingDto());

        service.changeStatus(io.github.maxim.TestIds.id(10), request(ListingStatusType.MODERATION, null), "o@t.com");

        assertEquals(ListingStatusType.MODERATION, l.getStatus());
        ArgumentCaptor<ListingStatusHistory> captor = ArgumentCaptor.forClass(ListingStatusHistory.class);
        verify(history).save(captor.capture());
        assertEquals(ListingStatusType.DRAFT, captor.getValue().getOldStatus());
        assertEquals(ListingStatusType.MODERATION, captor.getValue().getNewStatus());
        assertEquals(owner, captor.getValue().getUpdatedBy());
    }

    @Test
    void strangerCannotChange_noHistoryWritten() {
        User owner = user(io.github.maxim.TestIds.id(1), "o@t.com", RoleType.USER);
        User stranger = user(io.github.maxim.TestIds.id(2), "s@t.com", RoleType.USER);
        Listing l = listing(ListingStatusType.DRAFT, owner);
        when(dao.findById(io.github.maxim.TestIds.id(10))).thenReturn(Optional.of(l));
        when(users.findByEmail("s@t.com")).thenReturn(Optional.of(stranger));

        assertThrows(AccessDeniedException.class, () ->
                service.changeStatus(io.github.maxim.TestIds.id(10), request(ListingStatusType.MODERATION, null), "s@t.com"));

        assertEquals(ListingStatusType.DRAFT, l.getStatus());
        verify(history, never()).save(any());
    }

    @Test
    void moderatorCannotBlockListingEvenWhenProvidingReason() {
        User owner = user(io.github.maxim.TestIds.id(1), "o@t.com", RoleType.USER);
        User moderator = user(io.github.maxim.TestIds.id(3), "m@t.com", RoleType.MODERATOR);
        Listing l = listing(ListingStatusType.ACTIVE, owner);
        when(dao.findById(io.github.maxim.TestIds.id(10))).thenReturn(Optional.of(l));
        when(users.findByEmail("m@t.com")).thenReturn(Optional.of(moderator));

        assertThrows(AccessDeniedException.class, () ->
                service.changeStatus(io.github.maxim.TestIds.id(10), request(ListingStatusType.BLOCKED, "reason"), "m@t.com"));

        assertEquals(ListingStatusType.ACTIVE, l.getStatus());
        verify(history, never()).save(any());
    }
}
