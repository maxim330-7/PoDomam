package io.github.maxim.security;

import io.github.maxim.entity.Dialog;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.MessageRepository;
import io.github.maxim.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component("authorization")
@Transactional(readOnly = true)
public class AuthorizationService {
    private final UserRepository users;
    private final ListingRepository listings;
    private final ListingImageRepository images;
    private final DialogRepository dialogs;
    private final MessageRepository messages;

    public AuthorizationService(UserRepository users, ListingRepository listings,
                                ListingImageRepository images, DialogRepository dialogs,
                                MessageRepository messages) {
        this.users = users;
        this.listings = listings;
        this.images = images;
        this.dialogs = dialogs;
        this.messages = messages;
    }

    public boolean isCurrentUser(Long userId, String email) {
        return userId != null && users.findByEmail(email)
                .map(user -> userId.equals(user.getUserId())).orElse(false);
    }

    public boolean canCreateListing(Long sellerId, String email) {
        return isCurrentUser(sellerId, email);
    }

    public boolean ownsListing(Long listingId, String email) {
        return listings.findById(listingId)
                .map(listing -> listing.getSeller() != null && email.equals(listing.getSeller().getEmail()))
                .orElse(false);
    }

    public boolean canChangeListingStatus(Long listingId, ListingStatusType requestedStatus, Long performedById,
                                          Authentication authentication) {
        if (!isCurrentUser(performedById, authentication.getName())) return false;
        if (hasRole(authentication, "ROLE_ADMIN")) return true;
        if (!hasRole(authentication, "ROLE_MODERATOR")) return false;
        if (requestedStatus != ListingStatusType.MODERATION && requestedStatus != ListingStatusType.ACTIVE) return false;
        return listings.findById(listingId)
                .map(listing -> listing.getStatus() == null || !"BLOCKED".equals(listing.getStatus().name()))
                .orElse(false);
    }

    public boolean ownsImage(Long imageId, String email) {
        return images.findById(imageId)
                .map(image -> image.getListing() != null && image.getListing().getSeller() != null
                        && email.equals(image.getListing().getSeller().getEmail()))
                .orElse(false);
    }

    public boolean ownsDialog(Long dialogId, String email) {
        return dialogs.findById(dialogId)
                .map(dialog -> dialog.getBuyer() != null && email.equals(dialog.getBuyer().getEmail()))
                .orElse(false);
    }

    public boolean canAccessDialog(Long dialogId, Authentication authentication) {
        return dialogs.findById(dialogId).map(dialog -> canAccessDialog(dialog, authentication)).orElse(false);
    }

    public boolean canCreateDialog(Long buyerId, String email) {
        return isCurrentUser(buyerId, email);
    }

    public boolean canAssignSupportAgent(Long dialogId, Long adminId, Authentication authentication) {
        if (!hasRole(authentication, "ROLE_ADMIN") && !hasRole(authentication, "ROLE_MODERATOR")) return false;
        if (adminId == null) return false;
        return dialogs.findById(dialogId).filter(dialog -> dialog.getListing() == null).isPresent()
                && users.findById(adminId).map(assignedUser ->
                (assignedUser.getRole().name().equals("ADMIN") || assignedUser.getRole().name().equals("MODERATOR"))
                        && (hasRole(authentication, "ROLE_ADMIN")
                        || users.findByEmail(authentication.getName())
                        .map(currentUser -> currentUser.getUserId().equals(adminId)).orElse(false)))
                .orElse(false);
    }

    public boolean canCreateMessage(Long dialogId, Long senderId, Authentication authentication) {
        return canAccessDialog(dialogId, authentication) && isCurrentUser(senderId, authentication.getName());
    }

    public boolean canReadMessage(Long messageId, Authentication authentication) {
        return messages.findById(messageId)
                .map(message -> message.getDialog() != null && canAccessDialog(message.getDialog(), authentication))
                .orElse(false);
    }

    public boolean canModifyMessage(Long messageId, Authentication authentication) {
        return messages.findById(messageId).map(message -> message.getSender() != null
                && authentication.getName().equals(message.getSender().getEmail())
                && message.getDialog() != null && canAccessDialog(message.getDialog(), authentication))
                .orElse(false);
    }

    public boolean canMarkMessageRead(Long messageId, Authentication authentication) {
        return messages.findById(messageId).map(message -> message.getSender() != null
                && !authentication.getName().equals(message.getSender().getEmail())
                && message.getDialog() != null && canAccessDialog(message.getDialog(), authentication))
                .orElse(false);
    }

    public boolean canCreateFavorite(Long userId, String email) {
        return isCurrentUser(userId, email);
    }

    public boolean canManageFavorite(Long listingId, Long userId, String email) {
        return isCurrentUser(userId, email);
    }

    public boolean canManageBlocks(Long blockedById, String email) {
        return isCurrentUser(blockedById, email);
    }

    public boolean canReadBlock(Long blockedById, Long blockedUserId, String email) {
        return isCurrentUser(blockedById, email) || isCurrentUser(blockedUserId, email);
    }

    private boolean canAccessDialog(Dialog dialog, Authentication authentication) {
        if (dialog.getBuyer() != null && authentication.getName().equals(dialog.getBuyer().getEmail())) return true;
        if (dialog.getListing() != null && dialog.getListing().getSeller() != null
                && authentication.getName().equals(dialog.getListing().getSeller().getEmail())) return true;
        return dialog.getListing() == null && dialog.getAssignedAdmin() != null
                && authentication.getName().equals(dialog.getAssignedAdmin().getEmail())
                && (hasRole(authentication, "ROLE_MODERATOR") || hasRole(authentication, "ROLE_ADMIN"));
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> role.equals(authority.getAuthority()));
    }
}
