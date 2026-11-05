package io.github.maxim.service;

import io.github.maxim.dto.CreateDialogDto;
import io.github.maxim.dto.DialogDto;
import io.github.maxim.dto.mapper.DialogMapper;
import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.User;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.security.AuthorizationService;
import io.github.maxim.service.serviceimpl.DialogServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DialogServiceImplTest {
    @Mock DialogRepository repository;
    @Mock DialogMapper mapper;
    @Mock UserRepository userRepository;
    @Mock ListingRepository listingRepository;
    @Mock Logger logger;
    @Mock AuthorizationService authorization;
    @InjectMocks DialogServiceImpl service;

    @Test
    void createSupportDialog_usesAuthenticatedBuyerAndReturnsMappedResult() {
        User buyer = new User();
        buyer.setUserId(io.github.maxim.TestIds.id(7));
        CreateDialogDto request = new CreateDialogDto(null, io.github.maxim.TestIds.id(999), io.github.maxim.TestIds.id(500));
        Dialog saved = new Dialog();
        saved.setDialogId(io.github.maxim.TestIds.id(12));
        DialogDto expected = new DialogDto();

        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(buyer));
        when(repository.findSupportDialogByBuyerId(io.github.maxim.TestIds.id(7))).thenReturn(Optional.empty());
        when(repository.save(any(Dialog.class))).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(expected);

        assertEquals(expected, service.create(request, "buyer@example.com"));

        ArgumentCaptor<Dialog> captor = ArgumentCaptor.forClass(Dialog.class);
        verify(repository).save(captor.capture());
        assertEquals(io.github.maxim.TestIds.id(7), captor.getValue().getBuyer().getUserId());
        assertEquals(null, captor.getValue().getAssignedAdmin());
        verify(repository).findSupportDialogByBuyerId(io.github.maxim.TestIds.id(7));
    }

    @Test
    void createListingDialog_deniesBlockedPairBeforeLookingForExistingDialog() {
        User buyer = new User();
        buyer.setUserId(io.github.maxim.TestIds.id(7));
        io.github.maxim.entity.Listing listing = new io.github.maxim.entity.Listing();
        listing.setListingId(io.github.maxim.TestIds.id(19));
        CreateDialogDto request = new CreateDialogDto(io.github.maxim.TestIds.id(19), io.github.maxim.TestIds.id(999), null);
        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(buyer));
        when(listingRepository.findById(io.github.maxim.TestIds.id(19))).thenReturn(Optional.of(listing));
        when(authorization.canCreateDialog(io.github.maxim.TestIds.id(7), io.github.maxim.TestIds.id(19), "buyer@example.com")).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                () -> service.create(request, "buyer@example.com"));

        verify(repository, org.mockito.Mockito.never()).findByListingIdAndBuyerId(io.github.maxim.TestIds.id(19), io.github.maxim.TestIds.id(7));
    }

    @Test
    void getDialogsForUser_usesTheRequestedUsersRepositoryQuery() {
        when(authorization.isCurrentUser(io.github.maxim.TestIds.id(7), "buyer@example.com")).thenReturn(true);
        when(repository.findAccessibleByUserId(io.github.maxim.TestIds.id(7), 0, 20)).thenReturn(List.of());

        assertEquals(List.of(), service.getDialogsForUser(io.github.maxim.TestIds.id(7), "buyer@example.com", 0, 20).getContent());
        verify(repository).findAccessibleByUserId(io.github.maxim.TestIds.id(7), 0, 20);
    }

    @Test
    void getSupportQueue_checksStaffAuthorizationAndUsesSupportQuery() {
        when(authorization.isStaff("staff@example.com")).thenReturn(true);
        when(repository.findAllSupportDialogs(0, 20)).thenReturn(List.of());

        assertEquals(List.of(), service.getAllSupportDialogs("staff@example.com", 0, 20).getContent());
        verify(repository).findAllSupportDialogs(0, 20);
    }

    @Test
    void deleteDialog_checksParticipationAndDeletesById() {
        when(authorization.canReadDialog(io.github.maxim.TestIds.id(9), "buyer@example.com")).thenReturn(true);
        when(repository.findById(io.github.maxim.TestIds.id(9))).thenReturn(Optional.of(new Dialog()));

        service.deleteDialog(io.github.maxim.TestIds.id(9), "buyer@example.com");

        verify(repository).findById(io.github.maxim.TestIds.id(9));
        verify(repository).deleteById(io.github.maxim.TestIds.id(9));
    }
}
