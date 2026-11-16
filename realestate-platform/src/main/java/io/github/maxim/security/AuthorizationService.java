package io.github.maxim.security;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;

import io.github.maxim.entity.Dialog;
import io.github.maxim.entity.Listing;
import io.github.maxim.entity.ListingImage;
import io.github.maxim.entity.ListingStatusHistory;
import io.github.maxim.entity.Message;
import io.github.maxim.entity.User;
import io.github.maxim.exception.ApiException;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component("authorization")
@Transactional(readOnly = true)
public class AuthorizationService {
    private final UserRepository users;
    private final GenericDao<Listing, UUID> listingDao;
    private final GenericDao<ListingImage, UUID> imageDao;
    private final GenericDao<Dialog, UUID> dialogDao;
    private final GenericDao<Message, UUID> messageDao;
    private final GenericDao<ListingStatusHistory, UUID> historyDao;
    private final BlockedUserRepository blocks;

    public AuthorizationService(UserRepository users,
                                GenericDao<Listing, UUID> listingDao,
                                GenericDao<ListingImage, UUID> imageDao,
                                GenericDao<Dialog, UUID> dialogDao,
                                GenericDao<Message, UUID> messageDao,
                                GenericDao<ListingStatusHistory, UUID> historyDao,
                                BlockedUserRepository blocks) {
        this.users = users;
        this.listingDao = listingDao;
        this.imageDao = imageDao;
        this.dialogDao = dialogDao;
        this.messageDao = messageDao;
        this.historyDao = historyDao;
        this.blocks = blocks;
    }

    public UUID getCurrentUserId(String email) {
        return users.findByEmail(email)
                .map(User::getUserId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Пользователь не найден"));
    }

    public boolean isCurrentUser(UUID userId, String email) {
        return findUser(email).map(user -> user.getUserId().equals(userId)).orElse(false);
    }

    public boolean isAccountWritable(String email) {
        return findUser(email).map(user -> user.getDeletedAt() == null && !user.isBlocked()).orElse(false);
    }

    public boolean isAccountNotDeleted(String email) {
        return findUser(email).map(user -> user.getDeletedAt() == null).orElse(false);
    }

    public boolean isListingOwner(UUID listingId, String email) {
        return findUser(email).flatMap(user -> Optional.ofNullable(listingDao.find(listingId))
                        .map(listing -> listing.getSeller().getUserId().equals(user.getUserId())))
                .orElse(false);
    }

    public boolean canReadListing(UUID listingId, String email) {
        Optional<Listing> listingOpt = Optional.ofNullable(listingDao.find(listingId));
        if (listingOpt.isEmpty()) return false;

        Listing listing = listingOpt.get();

        if (listing.getDeletedAt() != null) {
            return isAdmin(email);
        }

        if (isStaff(email) || isListingOwner(listingId, email)) return true;
        return isPublicListing(listing);
    }

    public boolean canManageListingImage(UUID imageId, String email) {
        return findImage(imageId).map(image -> isStaff(email)
                        || isListingOwner(image.getListing().getListingId(), email))
                .orElse(false);
    }

    public boolean canReadImage(UUID imageId, String email) {
        Optional<ListingImage> image = findImage(imageId);
        if (image.isEmpty()) return false;
        if (isStaff(email) || isListingOwner(image.get().getListing().getListingId(), email)) return true;
        return isPublicListing(image.get().getListing());
    }

    public boolean canReadListingStats(UUID listingId, String email) {
        return isAdmin(email) || isListingOwner(listingId, email);
    }

    public boolean canReadStatusHistoryEntry(UUID entryId, String email) {
        Optional<ListingStatusHistory> entry = Optional.ofNullable(historyDao.find(entryId));
        return entry.map(item -> isStaff(email)
                        || (item.getListing() != null
                        && isListingOwner(item.getListing().getListingId(), email)))
                .orElse(false);
    }

    public boolean canReadListingStatusHistory(UUID listingId, String email) {
        return isStaff(email) || isListingOwner(listingId, email);
    }

    public boolean isBlockInitiator(UUID blockedByUserId, String email) {
        return isCurrentUser(blockedByUserId, email);
    }

    public boolean isBlockedUser(UUID blockedUserId, String email) {
        return isCurrentUser(blockedUserId, email);
    }

    public boolean canReadDialog(UUID dialogId, String email) {
        Optional<Dialog> dialog = Optional.ofNullable(dialogDao.find(dialogId));
        Optional<User> actor = findUser(email);
        if (dialog.isEmpty() || actor.isEmpty()) return false;
        return isDialogParticipant(dialog.get(), actor.get());
    }

    public boolean canClaimSupportDialog(UUID dialogId, String email) {
        Optional<Dialog> dialog = Optional.ofNullable(dialogDao.find(dialogId));
        Optional<User> actor = findUser(email);
        return dialog.isPresent() && actor.isPresent()
                && isStaff(actor.get()) && actor.get().getDeletedAt() == null && !actor.get().isBlocked()
                && dialog.get().getListing() == null && dialog.get().getAssignedAdmin() == null;
    }

    public boolean canReleaseSupportDialog(UUID dialogId, String email) {
        Optional<Dialog> dialog = Optional.ofNullable(dialogDao.find(dialogId));
        Optional<User> actor = findUser(email);
        return dialog.isPresent() && actor.isPresent()
                && dialog.get().getListing() == null
                && dialog.get().getAssignedAdmin() != null
                && dialog.get().getAssignedAdmin().getUserId().equals(actor.get().getUserId())
                && actor.get().getDeletedAt() == null
                && !actor.get().isBlocked();
    }

    public boolean canCreateDialog(UUID buyerId, UUID listingId, String email) {
        Optional<User> buyer = findUser(email);
        if (buyer.isEmpty() || !buyer.get().getUserId().equals(buyerId)
                || buyer.get().getDeletedAt() != null) return false;
        if (listingId == null) return true;
        Optional<Listing> listing = Optional.ofNullable(listingDao.find(listingId));
        return listing.isPresent() && isPublicListing(listing.get())
                && !listing.get().getSeller().getUserId().equals(buyerId)
                && !areBlocked(buyerId, listing.get().getSeller().getUserId());
    }

    public boolean canStartDialogWith(UUID buyerId, UUID sellerId) {
        return buyerId != null && sellerId != null && !buyerId.equals(sellerId)
                && !areBlocked(buyerId, sellerId);
    }

    public boolean canReadMessage(UUID messageId, String email) {
        return Optional.ofNullable(messageDao.find(messageId))
                .map(message -> canReadDialog(message.getDialog().getDialogId(), email))
                .orElse(false);
    }

    public boolean canReadMessagesInDialog(UUID dialogId, String email) {
        return canReadDialog(dialogId, email);
    }

    public boolean canSendMessage(UUID dialogId, String email) {
        Optional<User> actor = findUser(email);
        Optional<Dialog> dialog = Optional.ofNullable(dialogDao.find(dialogId));
        if (actor.isEmpty() || dialog.isEmpty() || actor.get().isBlocked()
                || actor.get().getDeletedAt() != null
                || !isDialogParticipant(dialog.get(), actor.get())) return false;

        UUID otherUserId = otherParticipantId(dialog.get(), actor.get().getUserId());
        return otherUserId == null || !areBlocked(actor.get().getUserId(), otherUserId);
    }

    public boolean canEditMessage(UUID messageId, String email) {
        Optional<Message> message = Optional.ofNullable(messageDao.find(messageId));
        Optional<User> actor = findUser(email);
        if (message.isEmpty() || actor.isEmpty()
                || !message.get().getSender().getUserId().equals(actor.get().getUserId())
                || actor.get().isBlocked() || actor.get().getDeletedAt() != null) return false;
        UUID otherUserId = otherParticipantId(message.get().getDialog(), actor.get().getUserId());
        return otherUserId == null || !areBlocked(actor.get().getUserId(), otherUserId);
    }

    public boolean canDeleteMessage(UUID messageId, String email) {
        Optional<Message> message = Optional.ofNullable(messageDao.find(messageId));
        Optional<User> actor = findUser(email);
        if (message.isEmpty() || actor.isEmpty()
                || !message.get().getSender().getUserId().equals(actor.get().getUserId())
                || actor.get().getDeletedAt() != null) return false;
        UUID otherUserId = otherParticipantId(message.get().getDialog(), actor.get().getUserId());
        return otherUserId == null || !areBlocked(actor.get().getUserId(), otherUserId);
    }

    public boolean canReadFavorites(UUID userId, String email) {
        return isStaff(email) || isCurrentUser(userId, email);
    }

    public boolean canDeleteFavorite(UUID userId, String email) {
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
        UUID actorId = actor.getUserId();
        if (dialog.getBuyer() != null && dialog.getBuyer().getUserId().equals(actorId)) return true;
        if (dialog.getListing() != null) {
            return dialog.getListing().getSeller() != null
                    && dialog.getListing().getSeller().getUserId().equals(actorId);
        }
        return dialog.getAssignedAdmin() != null
                && dialog.getAssignedAdmin().getUserId().equals(actorId);
    }

    private UUID otherParticipantId(Dialog dialog, UUID actorId) {
        if (dialog.getListing() == null) {
            if (dialog.getBuyer() != null && !dialog.getBuyer().getUserId().equals(actorId)) {
                return dialog.getBuyer().getUserId();
            }
            return null;
        }
        UUID buyerId = dialog.getBuyer().getUserId();
        UUID sellerId = dialog.getListing().getSeller().getUserId();
        if (buyerId.equals(actorId)) return sellerId;
        if (sellerId.equals(actorId)) return buyerId;
        return null;
    }

    private boolean areBlocked(UUID firstUserId, UUID secondUserId) {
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

    private Optional<ListingImage> findImage(UUID imageId) {
        return Optional.ofNullable(imageDao.find(imageId));
    }

}
