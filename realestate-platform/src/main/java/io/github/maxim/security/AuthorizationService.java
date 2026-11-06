package io.github.maxim.security;

import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.Message;
import io.github.maxim.entity.User;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.ListingStatusHistoryRepository;
import io.github.maxim.repository.MessageRepository;
import io.github.maxim.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;

@Component("authorization")
@Transactional(readOnly = true)
public class AuthorizationService {
    private final UserRepository users;
    private final ListingRepository listings;
    private final ListingImageRepository images;
    private final DialogRepository dialogs;
    private final MessageRepository messages;
    private final BlockedUserRepository blocks;
    private final ListingStatusHistoryRepository history;

    public AuthorizationService(UserRepository users, ListingRepository listings,
                                ListingImageRepository images, DialogRepository dialogs,
                                MessageRepository messages, BlockedUserRepository blocks,
                                ListingStatusHistoryRepository history) {
        this.users = users;
        this.listings = listings;
        this.images = images;
        this.dialogs = dialogs;
        this.messages = messages;
        this.blocks = blocks;
        this.history = history;
    }

    public Long getCurrentUserId(String email) {
        return users.findByEmail(email)
                .map(User::getUserId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    public boolean isCurrentUser(Long userId, String email) {
        return findUser(email).map(user -> user.getUserId().equals(userId)).orElse(false);
    }

    public boolean isAccountWritable(String email) {
        return findUser(email).map(user -> user.getDeletedAt() == null && !user.isBlocked()).orElse(false);
    }

    public boolean isAccountNotDeleted(String email) {
        return findUser(email).map(user -> user.getDeletedAt() == null).orElse(false);
    }

    public boolean isListingOwner(Long listingId, String email) {
        return findUser(email).flatMap(user -> listings.findById(listingId)
                        .map(listing -> listing.getSeller().getUserId().equals(user.getUserId())))
                .orElse(false);
    }

    public boolean canReadListing(Long listingId, String email) {
        Optional<Listing> listing = listings.findById(listingId);
        if (listing.isEmpty()) return false;
        if (isStaff(email) || isListingOwner(listingId, email)) return true;
        return isPublicListing(listing.get());
    }

    public boolean canReadPublicListing(Long listingId, String email) {
        Optional<Listing> listing = listings.findById(listingId);
        if (listing.isEmpty()) return false;
        return isStaff(email) || isPublicListing(listing.get());
    }

    public boolean canManageListingImage(Long imageId, String email) {
        return findImage(imageId).map(image -> isStaff(email)
                        || isListingOwner(image.getListing().getListingId(), email))
                .orElse(false);
    }

    public boolean canReadImage(Long imageId, String email) {
        Optional<ListingImage> image = findImage(imageId);
        if (image.isEmpty()) return false;
        if (isStaff(email) || isListingOwner(image.get().getListing().getListingId(), email)) return true;
        return isPublicListing(image.get().getListing());
    }

    public boolean canReadListingStats(Long listingId, String email) {
        return isAdmin(email) || isListingOwner(listingId, email);
    }

    public boolean canReadStatusHistoryEntry(Long entryId, String email) {
        Optional<ListingStatusHistory> entry = history.findById(entryId);
        return entry.map(item -> isStaff(email)
                        || (item.getListing() != null
                        && isListingOwner(item.getListing().getListingId(), email)))
                .orElse(false);
    }

    public boolean canReadListingStatusHistory(Long listingId, String email) {
        return isStaff(email) || isListingOwner(listingId, email);
    }

    public boolean isBlockInitiator(Long blockedByUserId, String email) {
        return isCurrentUser(blockedByUserId, email);
    }

    public boolean isBlockedUser(Long blockedUserId, String email) {
        return isCurrentUser(blockedUserId, email);
    }

    public boolean canReadDialog(Long dialogId, String email) {
        Optional<Dialog> dialog = dialogs.findById(dialogId);
        Optional<User> actor = findUser(email);
        if (dialog.isEmpty() || actor.isEmpty()) return false;
        return isDialogParticipant(dialog.get(), actor.get());
    }

    public boolean canClaimSupportDialog(Long dialogId, String email) {
        Optional<Dialog> dialog = dialogs.findById(dialogId);
        Optional<User> actor = findUser(email);
        return dialog.isPresent() && actor.isPresent()
                && isStaff(actor.get()) && actor.get().getDeletedAt() == null && !actor.get().isBlocked()
                && dialog.get().getListing() == null && dialog.get().getAssignedAdmin() == null;
    }

    public boolean canCreateDialog(Long buyerId, Long listingId, String email) {
        Optional<User> buyer = findUser(email);
        if (buyer.isEmpty() || !buyer.get().getUserId().equals(buyerId)
                || buyer.get().getDeletedAt() != null) return false;
        if (listingId == null) return true;
        Optional<Listing> listing = listings.findById(listingId);
        return listing.isPresent() && isPublicListing(listing.get())
                && !listing.get().getSeller().getUserId().equals(buyerId)
                && !areBlocked(buyerId, listing.get().getSeller().getUserId());
    }

    public boolean canStartDialogWith(Long buyerId, Long sellerId) {
        return buyerId != null && sellerId != null && !buyerId.equals(sellerId)
                && !areBlocked(buyerId, sellerId);
    }

    public boolean canReadMessage(Long messageId, String email) {
        return messages.findById(messageId)
                .map(message -> canReadDialog(message.getDialog().getDialogId(), email))
                .orElse(false);
    }

    public boolean canReadMessagesInDialog(Long dialogId, String email) {
        return canReadDialog(dialogId, email);
    }

    public boolean canSendMessage(Long dialogId, String email) {
        Optional<User> actor = findUser(email);
        Optional<Dialog> dialog = dialogs.findById(dialogId);
        if (actor.isEmpty() || dialog.isEmpty() || actor.get().isBlocked()
                || actor.get().getDeletedAt() != null
                || !isDialogParticipant(dialog.get(), actor.get())) return false;

        Long otherUserId = otherParticipantId(dialog.get(), actor.get().getUserId());
        return otherUserId == null || !areBlocked(actor.get().getUserId(), otherUserId);
    }

    public boolean canEditMessage(Long messageId, String email) {
        Optional<Message> message = messages.findById(messageId);
        Optional<User> actor = findUser(email);
        if (message.isEmpty() || actor.isEmpty()
                || !message.get().getSender().getUserId().equals(actor.get().getUserId())
                || actor.get().isBlocked() || actor.get().getDeletedAt() != null
                || message.get().getSentAt() == null
                || message.get().getSentAt().plusHours(24).isBefore(LocalDateTime.now())) return false;
        Long otherUserId = otherParticipantId(message.get().getDialog(), actor.get().getUserId());
        return otherUserId == null || !areBlocked(actor.get().getUserId(), otherUserId);
    }

    public boolean canDeleteMessage(Long messageId, String email) {
        Optional<Message> message = messages.findById(messageId);
        Optional<User> actor = findUser(email);
        if (message.isEmpty() || actor.isEmpty()
                || !message.get().getSender().getUserId().equals(actor.get().getUserId())
                || actor.get().getDeletedAt() != null) return false;
        Long otherUserId = otherParticipantId(message.get().getDialog(), actor.get().getUserId());
        return otherUserId == null || !areBlocked(actor.get().getUserId(), otherUserId);
    }

    public boolean canReadFavorites(Long userId, String email) {
        return isStaff(email) || isCurrentUser(userId, email);
    }

    public boolean canDeleteFavorite(Long userId, String email) {
        return isCurrentUser(userId, email);
    }

    public boolean isStaff(String email) {
        return findUser(email).map(user -> this.isStaff(user)
                && user.getDeletedAt() == null && !user.isBlocked()).orElse(false);
    }

    public boolean isAdmin(String email) {
        return findUser(email).map(user -> user.getRole() == RoleType.ADMIN).orElse(false);
    }

    private boolean isDialogParticipant(Dialog dialog, User actor) {
        Long actorId = actor.getUserId();
        if (dialog.getBuyer() != null && dialog.getBuyer().getUserId().equals(actorId)) return true;
        if (dialog.getListing() != null) {
            return dialog.getListing().getSeller() != null
                    && dialog.getListing().getSeller().getUserId().equals(actorId);
        }
        return dialog.getAssignedAdmin() != null
                && dialog.getAssignedAdmin().getUserId().equals(actorId);
    }

    private Long otherParticipantId(Dialog dialog, Long actorId) {
        if (dialog.getListing() == null) {
            if (dialog.getBuyer() != null && !dialog.getBuyer().getUserId().equals(actorId)) {
                return dialog.getBuyer().getUserId();
            }
            return null;
        }
        Long buyerId = dialog.getBuyer().getUserId();
        Long sellerId = dialog.getListing().getSeller().getUserId();
        if (buyerId.equals(actorId)) return sellerId;
        if (sellerId.equals(actorId)) return buyerId;
        return null;
    }

    private boolean areBlocked(Long firstUserId, Long secondUserId) {
        return blocks.findByBlockedByUserIdAndBlockedUserId(firstUserId, secondUserId).isPresent()
                || blocks.findByBlockedByUserIdAndBlockedUserId(secondUserId, firstUserId).isPresent();
    }

    public boolean isPublicListing(Listing listing) {
        if (listing == null) return false;
        User seller = listing.getSeller();
        return listing.getStatus() == ListingStatusType.ACTIVE
                && listing.getDeletedAt() == null
                && seller != null
                && !seller.isBlocked()
                && seller.getDeletedAt() == null;
    }

    private boolean isStaff(User user) {
        return user.getRole() == RoleType.ADMIN || user.getRole() == RoleType.MODERATOR;
    }

    private Optional<User> findUser(String email) {
        return users.findByEmail(email);
    }

    private Optional<ListingImage> findImage(Long imageId) {
        return images.findById(imageId);
    }
}