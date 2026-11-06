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
        buyer.setUserId(7L);
        CreateDialogDto request = new CreateDialogDto(null, 999L, 500L);
        Dialog saved = new Dialog();
        saved.setDialogId(12L);
        DialogDto expected = new DialogDto();

        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(buyer));
        when(repository.findSupportDialogByBuyerId(7L)).thenReturn(Optional.empty());
        when(repository.save(any(Dialog.class))).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(expected);

        assertEquals(expected, service.create(request, "buyer@example.com"));

        ArgumentCaptor<Dialog> captor = ArgumentCaptor.forClass(Dialog.class);
        verify(repository).save(captor.capture());
        assertEquals(7L, captor.getValue().getBuyer().getUserId());
        assertEquals(null, captor.getValue().getAssignedAdmin());
        verify(repository).findSupportDialogByBuyerId(7L);
    }

    @Test
    void createListingDialog_deniesBlockedPairBeforeLookingForExistingDialog() {
        User buyer = new User();
        buyer.setUserId(7L);
        io.github.maxim.entity.Listing listing = new io.github.maxim.entity.Listing();
        listing.setListingId(19L);
        CreateDialogDto request = new CreateDialogDto(19L, 999L, null);
        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(buyer));
        when(listingRepository.findById(19L)).thenReturn(Optional.of(listing));
        when(authorization.canCreateDialog(7L, 19L, "buyer@example.com")).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                () -> service.create(request, "buyer@example.com"));

        verify(repository, org.mockito.Mockito.never()).findByListingIdAndBuyerId(19L, 7L);
    }

    @Test
    void getDialogsForUser_usesTheRequestedUsersRepositoryQuery() {
        when(authorization.isCurrentUser(7L, "buyer@example.com")).thenReturn(true);
        when(repository.findAccessibleByUserId(7L)).thenReturn(List.of());

        assertEquals(List.of(), service.getDialogsForUser(7L, "buyer@example.com"));
        verify(repository).findAccessibleByUserId(7L);
    }

    @Test
    void getSupportQueue_checksStaffAuthorizationAndUsesSupportQuery() {
        when(authorization.isStaff("staff@example.com")).thenReturn(true);
        when(repository.findAllSupportDialogs()).thenReturn(List.of());

        assertEquals(List.of(), service.getAllSupportDialogs("staff@example.com"));
        verify(repository).findAllSupportDialogs();
    }

    @Test
    void deleteDialog_checksParticipationAndDeletesById() {
        when(authorization.canReadDialog(9L, "buyer@example.com")).thenReturn(true);
        when(repository.findById(9L)).thenReturn(Optional.of(new Dialog()));

        service.deleteDialog(9L, "buyer@example.com");

        verify(repository).findById(9L);
        verify(repository).deleteById(9L);
    }
}
