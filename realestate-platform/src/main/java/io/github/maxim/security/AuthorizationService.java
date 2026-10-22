package io.github.maxim.security;

import io.github.maxim.entity.Dialog;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.MessageRepository;
import io.github.maxim.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.NoSuchElementException;

@Component("authorization")
@Transactional(readOnly = true)
public class AuthorizationService {
    private final UserRepository users;
    private final ListingRepository listings;
    private final ListingImageRepository images;
    private final DialogRepository dialogs;
    private final MessageRepository messages;
    private final BlockedUserRepository blocks;

    public AuthorizationService(UserRepository users, ListingRepository listings,
                                ListingImageRepository images, DialogRepository dialogs,
                                MessageRepository messages, BlockedUserRepository blocks) {
        this.users = users;
        this.listings = listings;
        this.images = images;
        this.dialogs = dialogs;
        this.messages = messages;
        this.blocks = blocks;
    }

    public Long getCurrentUserId(String email) {
        return users.findByEmail(email).map(user -> user.getUserId())
                .orElseThrow(() -> new NoSuchElementException("Authenticated user not found"));
    }

    //является ли пользователь с email (email) тем же, у кого userId
    public boolean isCurrentUser(Long userId, String email) {
        return userId != null && users.findByEmail(email)
                .map(user -> userId.equals(user.getUserId())).orElse(false);
    }

    //может ли текущий пользователь создать объявление от имени sellerId
    public boolean canCreateListing(Long sellerId, String email) {
        return isCurrentUser(sellerId, email);
    }

    //является ли текущий пользователь (email) продавцом объявления listingId
    public boolean ownsListing(Long listingId, String email) {
        return listings.findById(listingId)
                .map(listing -> listing.getSeller() != null && email.equals(listing.getSeller().getEmail()))
                .orElse(false);
    }

    //может ли пользователь с текущей ролью выполнить переход статуса объявления
    public boolean canChangeListingStatus(Long listingId,
                                          ListingStatusType requestedStatus,
                                          Authentication authentication) {
        // Admins can block and unblock. Moderators can only process unblocked listings.
        if (hasRole(authentication, "ROLE_ADMIN")) return true;
        if (!hasRole(authentication, "ROLE_MODERATOR")) return false;
        if (requestedStatus != ListingStatusType.MODERATION && requestedStatus != ListingStatusType.ACTIVE) return false;

        return listings.findById(listingId)
                .map(listing -> listing.getStatus() == null || !"BLOCKED".equals(listing.getStatus().name()))
                .orElse(false);
    }

    //является ли текущий пользователь владельцем объявления, к которому привязана картинка imageId
    public boolean ownsImage(Long imageId, String email) {
        return images.findById(imageId)
                .map(image -> image.getListing() != null && image.getListing().getSeller() != null
                        && email.equals(image.getListing().getSeller().getEmail()))
                .orElse(false);
    }

    //является ли текущий пользователь покупателем в диалоге dialogId. (только от себя)
    public boolean ownsDialog(Long dialogId, String email) {
        return dialogs.findById(dialogId)
                .map(dialog -> dialog.getBuyer() != null && email.equals(dialog.getBuyer().getEmail()))
                .orElse(false);
    }

    //может ли текущий пользователь читать диалог dialogId
    public boolean canAccessDialog(Long dialogId, Authentication authentication) {
        /**
         * Да,
         * Если ты покупатель
         * Если ты продавец объявления, к которому привязан диалог
         * Если диалог поддержки (listing == null) и ты назначенный админ/модератор
         * Иначе нет
         */
        return dialogs.findById(dialogId).map(dialog -> canAccessDialog(dialog, authentication)).orElse(false);
    }

    private boolean canAccessDialog(Dialog dialog, Authentication authentication) {
        if (dialog.getBuyer() != null && authentication.getName().equals(dialog.getBuyer().getEmail())) return true;
        if (dialog.getListing() != null && dialog.getListing().getSeller() != null
                && authentication.getName().equals(dialog.getListing().getSeller().getEmail())) return true;
        return dialog.getListing() == null && dialog.getAssignedAdmin() != null
                && authentication.getName().equals(dialog.getAssignedAdmin().getEmail())
                && (hasRole(authentication, "ROLE_MODERATOR") || hasRole(authentication, "ROLE_ADMIN"));
    }

    //можешь ли ты создать диалог от имени buyerId
    public boolean canCreateDialog(Long buyerId, Long listingId, String email) {
        if (!isCurrentUser(buyerId, email)) return false;
        if (listingId == null) return true;
        return listings.findById(listingId).map(listing -> {
            Long sellerId = listing.getSeller() == null ? null : listing.getSeller().getUserId();
            if (sellerId == null) return false;
            Long currentUserId = getCurrentUserId(email);
            return blocks.findByBlockedByUserIdAndBlockedUserId(sellerId, currentUserId).isEmpty()
                    && blocks.findByBlockedByUserIdAndBlockedUserId(currentUserId, sellerId).isEmpty();
        }).orElse(false);
    }

    //может ли текущий пользователь назначить adminId ответственным за диалог поддержки dialogId
    public boolean canAssignSupportAgent(Long dialogId, Long adminId, Authentication authentication) {
        /**
         * Ты должен быть ADMIN или MODERATOR.
         * adminId не должен быть null
         * Диалог должен существовать и быть диалогом поддержки (listing == null).
         * adminId должен указывать на ADMIN или MODERATOR
         * Если ты ADMIN — можешь назначить любого. Если ты MODERATOR — можешь назначить только себя.
         */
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

    //можешь ли ты отправить сообщение в диалог dialogId от имени senderId
    public boolean canCreateMessage(Long dialogId, Long senderId, Authentication authentication) {
        // ты должен иметь доступ к диалогу и senderId должен быть тобой.
        return canAccessDialog(dialogId, authentication) && isCurrentUser(senderId, authentication.getName());
    }

    // можешь ли ты прочитать сообщение messageId
    public boolean canReadMessage(Long messageId, Authentication authentication) {
        //сообщение должно принадлежать диалогу, к которому у тебя есть доступ
        return messages.findById(messageId)
                .map(message -> message.getDialog() != null && canAccessDialog(message.getDialog(), authentication))
                .orElse(false);
    }

    //можешь ли ты изменить/удалить сообщение messageId
    public boolean canModifyMessage(Long messageId, Authentication authentication) {
        //ты должен быть отправителем этого сообщения и иметь доступ к диалогу
        return messages.findById(messageId).map(message -> message.getSender() != null
                && authentication.getName().equals(message.getSender().getEmail())
                && message.getDialog() != null && canAccessDialog(message.getDialog(), authentication))
                .orElse(false);
    }

    //можешь ли ты пометить сообщение messageId как прочитанное.
    public boolean canMarkMessageRead(Long messageId, Authentication authentication) {
        // ты не должен быть отправителем (отправитель и так знает, что отправил) и должен иметь доступ к диалогу.
        return messages.findById(messageId).map(message -> message.getSender() != null
                && !authentication.getName().equals(message.getSender().getEmail())
                && message.getDialog() != null && canAccessDialog(message.getDialog(), authentication))
                .orElse(false);
    }

    //можешь ли ты добавить в избранное от имени userId.
    public boolean canCreateFavorite(Long userId, String email) {
        return isCurrentUser(userId, email);
    }

    //можешь ли ты управлять избранным (userId) для объявления listingId
    public boolean canManageFavorite(Long listingId, Long userId, String email) {
        return isCurrentUser(userId, email);
    }

    //можешь ли ты прочитать информацию о блокировке.
    public boolean canReadBlock(Long blockedById, Long blockedUserId, String email) {
        //ты тот кто блокировал, либо кого, либо не участник
        return isCurrentUser(blockedById, email) || isCurrentUser(blockedUserId, email);
    }

    //есть ли у текущего пользователя роль role.
    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> role.equals(authority.getAuthority()));
    }
}
