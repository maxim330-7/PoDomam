package io.github.maxim.security;

import io.github.maxim.entity.BlockedUser;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.User;
import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.MessageRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class AuthorizationServiceTest {
    @Mock private UserRepository users;
    @Mock private ListingRepository listings;
    @Mock private ListingImageRepository images;
    @Mock private DialogRepository dialogs;
    @Mock private MessageRepository messages;
    @Mock private BlockedUserRepository blocks;
    @Mock private ListingStatusHistoryRepository history;

    private AuthorizationService authorization;
    private User buyer;
    private User seller;
    private Listing listing;

    @BeforeEach
    void setUp() {
        authorization = new AuthorizationService(users, listings, images, dialogs, messages, blocks, history);
        buyer = new User();
        buyer.setUserId(io.github.maxim.TestIds.id(1));
        buyer.setEmail("buyer@example.com");
        seller = new User();
        seller.setUserId(io.github.maxim.TestIds.id(2));
        seller.setEmail("seller@example.com");
        listing = new Listing();
        listing.setListingId(io.github.maxim.TestIds.id(3));
        listing.setSeller(seller);
        listing.setStatus(io.github.maxim.enums.ListingStatusType.ACTIVE);
        lenient().when(users.findByEmail(buyer.getEmail())).thenReturn(Optional.of(buyer));
        lenient().when(listings.findById(io.github.maxim.TestIds.id(3))).thenReturn(Optional.of(listing));
    }

    @Test
    void canCreateDialog_shouldAllowWhenNeitherUserBlockedTheOther() {
        when(blocks.findByBlockedByUserIdAndBlockedUserId(io.github.maxim.TestIds.id(2), io.github.maxim.TestIds.id(1))).thenReturn(Optional.empty());
        when(blocks.findByBlockedByUserIdAndBlockedUserId(io.github.maxim.TestIds.id(1), io.github.maxim.TestIds.id(2))).thenReturn(Optional.empty());

        assertTrue(authorization.canCreateDialog(io.github.maxim.TestIds.id(1), io.github.maxim.TestIds.id(3), buyer.getEmail()));
    }

    @Test
    void canCreateDialog_shouldDenyWhenSellerBlockedBuyer() {
        when(blocks.findByBlockedByUserIdAndBlockedUserId(io.github.maxim.TestIds.id(1), io.github.maxim.TestIds.id(2))).thenReturn(Optional.empty());
        when(blocks.findByBlockedByUserIdAndBlockedUserId(io.github.maxim.TestIds.id(2), io.github.maxim.TestIds.id(1)))
                .thenReturn(Optional.of(new BlockedUser()));

        assertFalse(authorization.canCreateDialog(io.github.maxim.TestIds.id(1), io.github.maxim.TestIds.id(3), buyer.getEmail()));
    }

    @Test
    void canCreateDialog_shouldDenyWhenBuyerBlockedSeller() {
        when(blocks.findByBlockedByUserIdAndBlockedUserId(io.github.maxim.TestIds.id(1), io.github.maxim.TestIds.id(2)))
                .thenReturn(Optional.of(new BlockedUser()));

        assertFalse(authorization.canCreateDialog(io.github.maxim.TestIds.id(1), io.github.maxim.TestIds.id(3), buyer.getEmail()));
    }

    @Test
    void canCreateDialog_shouldRejectBuyerIdSpoofing() {
        assertFalse(authorization.canCreateDialog(io.github.maxim.TestIds.id(99), io.github.maxim.TestIds.id(3), buyer.getEmail()));
    }
}
