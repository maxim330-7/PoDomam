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

    /**
     * Возвращает ID текущего пользователя по email из Authentication.
     * Бросает 404, если пользователь не найден (не должен случаться при валидном JWT).
     */
    public Long getCurrentUserId(String email) {
        return users.findByEmail(email)
                .map(User::getUserId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    /**
     * Проверяет, что текущий пользователь — это пользователь с указанным ID.
     * Используется в @PreAuthorize для /api/users/{id} и подобных.
     */
    public boolean isCurrentUser(Long userId, String email) {
        return findUser(email).map(user -> user.getUserId().equals(userId)).orElse(false);
    }

    /**
     * Проверяет, что аккаунт не удалён и не заблокирован администратором.
     * Используется для write-операций (создание объявлений, сообщений и т.д.).
     */
    public boolean isAccountWritable(String email) {
        return findUser(email).map(user -> user.getDeletedAt() == null && !user.isBlocked()).orElse(false);
    }

    /**
     * Проверяет, что аккаунт не удалён (но может быть заблокирован).
     * Используется там, где блокировка не мешает действию (например, чтение).
     */
    public boolean isAccountNotDeleted(String email) {
        return findUser(email).map(user -> user.getDeletedAt() == null).orElse(false);
    }

    /**
     * Проверяет, что текущий пользователь — продавец объявления.
     * Используется в @PreAuthorize для редактирования/удаления объявления, статуса.
     */
    public boolean isListingOwner(Long listingId, String email) {
        return findUser(email).flatMap(user -> listings.findById(listingId)
                        .map(listing -> listing.getSeller().getUserId().equals(user.getUserId())))
                .orElse(false);
    }

    /**
     * Может ли пользователь прочитать объявление в любом статусе.
     * ADMIN/MODERATOR — любое; владелец — своё; остальные — только публичное (ACTIVE, не deleted, продавец не заблокирован).
     * Используется для GET /api/listings/{id}.
     */
    public boolean canReadListing(Long listingId, String email) {
        Optional<Listing> listing = listings.findById(listingId);
        if (listing.isEmpty()) return false;
        if (isStaff(email) || isListingOwner(listingId, email)) return true;
        return isPublicListing(listing.get());
    }

    /**
     * Может ли пользователь прочитать объявление как публичное (ACTIVE, не deleted, продавец активен).
     * ADMIN/MODERATOR — всегда; остальные — только если объявление публичное.
     * Используется для GET /api/listings/{id}/with-building и /api/images/listings/{listingId}.
     */
    public boolean canReadPublicListing(Long listingId, String email) {
        Optional<Listing> listing = listings.findById(listingId);
        if (listing.isEmpty()) return false;
        return isStaff(email) || isPublicListing(listing.get());
    }

    /**
     * Может ли пользователь управлять картинкой: ADMIN/MODERATOR или владелец объявления.
     * Используется для PUT/DELETE /api/images/{id}.
     */
    public boolean canManageListingImage(Long imageId, String email) {
        return findImage(imageId).map(image -> isStaff(email)
                        || isListingOwner(image.getListing().getListingId(), email))
                .orElse(false);
    }

    /**
     * Может ли пользователь прочитать картинку.
     * ADMIN/MODERATOR и владелец — любую; остальные — только если объявление публичное.
     * Используется для GET /api/images/{id}.
     */
    public boolean canReadImage(Long imageId, String email) {
        Optional<ListingImage> image = findImage(imageId);
        if (image.isEmpty()) return false;
        if (isStaff(email) || isListingOwner(image.get().getListing().getListingId(), email)) return true;
        return isPublicListing(image.get().getListing());
    }

    /**
     * Может ли пользователь видеть полную статистику объявления.
     * Только ADMIN или владелец объявления (MODERATOR — нет).
     * Используется для GET /api/stats/{listingId} и /ctr, /responses.
     */
    public boolean canReadListingStats(Long listingId, String email) {
        return isAdmin(email) || isListingOwner(listingId, email);
    }

    /**
     * Может ли пользователь видеть конкретную запись истории статусов.
     * ADMIN/MODERATOR — любую; владелец — только по своему объявлению.
     * Используется для GET /api/status-history/{id}.
     */
    public boolean canReadStatusHistoryEntry(Long entryId, String email) {
        Optional<ListingStatusHistory> entry = history.findById(entryId);
        return entry.map(item -> isStaff(email)
                        || (item.getListing() != null
                        && isListingOwner(item.getListing().getListingId(), email)))
                .orElse(false);
    }

    /**
     * Может ли пользователь видеть историю статусов объявления.
     * ADMIN/MODERATOR — любого; владелец — только своего.
     * Используется для GET /api/status-history/listings/{listingId}.
     */
    public boolean canReadListingStatusHistory(Long listingId, String email) {
        return isStaff(email) || isListingOwner(listingId, email);
    }

    /**
     * Проверяет, что текущий пользователь — инициатор блокировки.
     * Используется для GET/DELETE /api/blocked-users/blocked-by/{blockedByUserId}/blocked/{blockedUserId}.
     */
    public boolean isBlockInitiator(Long blockedByUserId, String email) {
        return isCurrentUser(blockedByUserId, email);
    }

    /**
     * Проверяет, что текущий пользователь — тот, кого заблокировали.
     * Используется для GET /api/blocked-users/of-user/{blockedUserId}.
     */
    public boolean isBlockedUser(Long blockedUserId, String email) {
        return isCurrentUser(blockedUserId, email);
    }

    /**
     * Может ли пользователь читать диалог.
     * Участник: buyer, seller (для диалога по объявлению) или assignedAdmin (для support).
     * Используется для GET /api/dialogs/{id} и GET /api/messages/{id}, /dialogs/{dialogId}.
     */
    public boolean canReadDialog(Long dialogId, String email) {
        Optional<Dialog> dialog = dialogs.findById(dialogId);
        Optional<User> actor = findUser(email);
        if (dialog.isEmpty() || actor.isEmpty()) return false;
        return isDialogParticipant(dialog.get(), actor.get());
    }

    /**
     * Может ли сотрудник подключиться к support-диалогу.
     * Только ADMIN/MODERATOR, аккаунт активен, диалог support (listing == null) и ещё не назначен.
     * Используется для PUT /api/dialogs/{id}.
     */
    public boolean canClaimSupportDialog(Long dialogId, String email) {
        Optional<Dialog> dialog = dialogs.findById(dialogId);
        Optional<User> actor = findUser(email);
        return dialog.isPresent() && actor.isPresent()
                && isStaff(actor.get()) && actor.get().getDeletedAt() == null && !actor.get().isBlocked()
                && dialog.get().getListing() == null && dialog.get().getAssignedAdmin() == null;
    }

    /**
     * Может ли пользователь создать диалог по объявлению.
     * buyerId должен совпадать с текущим; объявление публичное; buyer != seller; нет персональной блокировки.
     * Используется для POST /api/dialogs.
     */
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

    /**
     * Можно ли начать диалог между двумя пользователями (не самим собой, без блокировки).
     * Используется как вспомогательная логика (не эндпоинт).
     */
    public boolean canStartDialogWith(Long buyerId, Long sellerId) {
        return buyerId != null && sellerId != null && !buyerId.equals(sellerId)
                && !areBlocked(buyerId, sellerId);
    }

    /**
     * Может ли пользователь прочитать сообщение (через участие в его диалоге).
     * Используется для GET /api/messages/{id}.
     */
    public boolean canReadMessage(Long messageId, String email) {
        return messages.findById(messageId)
                .map(message -> canReadDialog(message.getDialog().getDialogId(), email))
                .orElse(false);
    }

    /**
     * Может ли пользователь читать сообщения в диалоге (алиас canReadDialog).
     * Используется для GET /api/messages/dialogs/{dialogId}.
     */
    public boolean canReadMessagesInDialog(Long dialogId, String email) {
        return canReadDialog(dialogId, email);
    }

    /**
     * Может ли пользователь отправить сообщение в диалог.
     * Участник, аккаунт не заблокирован/не удалён, между участниками нет персональной блокировки.
     * Используется для POST /api/messages.
     */
    public boolean canSendMessage(Long dialogId, String email) {
        Optional<User> actor = findUser(email);
        Optional<Dialog> dialog = dialogs.findById(dialogId);
        if (actor.isEmpty() || dialog.isEmpty() || actor.get().isBlocked()
                || actor.get().getDeletedAt() != null
                || !isDialogParticipant(dialog.get(), actor.get())) return false;

        Long otherUserId = otherParticipantId(dialog.get(), actor.get().getUserId());
        return otherUserId == null || !areBlocked(actor.get().getUserId(), otherUserId);
    }

    /**
     * Может ли пользователь отредактировать сообщение.
     * Автор, аккаунт активен, не прошло 24 часа с отправки, нет персональной блокировки.
     * Используется для PUT /api/messages/{id}.
     */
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

    /**
     * Может ли пользователь удалить сообщение.
     * Автор, аккаунт не удалён, нет персональной блокировки.
     * Используется для DELETE /api/messages/{id}.
     */
    public boolean canDeleteMessage(Long messageId, String email) {
        Optional<Message> message = messages.findById(messageId);
        Optional<User> actor = findUser(email);
        if (message.isEmpty() || actor.isEmpty()
                || !message.get().getSender().getUserId().equals(actor.get().getUserId())
                || actor.get().getDeletedAt() != null) return false;
        Long otherUserId = otherParticipantId(message.get().getDialog(), actor.get().getUserId());
        return otherUserId == null || !areBlocked(actor.get().getUserId(), otherUserId);
    }

    /**
     * Может ли пользователь видеть избранное пользователя.
     * ADMIN/MODERATOR — любое; сам пользователь — своё.
     * Используется для GET /api/favorites/users/{userId}.
     */
    public boolean canReadFavorites(Long userId, String email) {
        return isStaff(email) || isCurrentUser(userId, email);
    }

    /**
     * Может ли пользователь удалить запись из избранного.
     * Только сам пользователь (владелец записи).
     * Используется для DELETE /api/favorites/listings/{listingId}/users/{userId}.
     */
    public boolean canDeleteFavorite(Long userId, String email) {
        return isCurrentUser(userId, email);
    }

    /**
     * Является ли пользователь сотрудником (ADMIN или MODERATOR).
     * Дополнительно: аккаунт не удалён и не заблокирован.
     * Используется как проверка во многих местах и в @PreAuthorize.
     */
    public boolean isStaff(String email) {
        return findUser(email).map(user -> this.isStaff(user)
                && user.getDeletedAt() == null && !user.isBlocked()).orElse(false);
    }

    /**
     * Является ли пользователь ADMIN (без проверки блокировки/удаления).
     * Используется для canReadListingStats.
     */
    public boolean isAdmin(String email) {
        return findUser(email).map(user -> user.getRole() == RoleType.ADMIN).orElse(false);
    }

    /**
     * Участник ли пользователь диалога:
     * buyer, seller (для объявления) или assignedAdmin (для support).
     * Вспомогательный метод для canReadDialog / canSendMessage.
     */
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

    /**
     * Возвращает ID второго участника диалога (не текущего).
     * Для support-диалога (listing == null) — buyer.
     * Вспомогательный метод для проверки блокировок при отправке/редактировании.
     */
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

    /**
     * Есть ли персональная блокировка между двумя пользователями (в любую сторону).
     * Вспомогательный метод для canCreateDialog / canSendMessage / canEditMessage / canDeleteMessage.
     */
    private boolean areBlocked(Long firstUserId, Long secondUserId) {
        return blocks.findByBlockedByUserIdAndBlockedUserId(firstUserId, secondUserId).isPresent()
                || blocks.findByBlockedByUserIdAndBlockedUserId(secondUserId, firstUserId).isPresent();
    }

    /**
     * Публичное ли объявление: ACTIVE, не soft-deleted, продавец не заблокирован и не удалён.
     * Вспомогательный метод для canReadListing / canReadPublicListing / canReadImage.
     */
    public boolean isPublicListing(Listing listing) {
        if (listing == null) return false;
        User seller = listing.getSeller();
        return listing.getStatus() == ListingStatusType.ACTIVE
                && listing.getDeletedAt() == null
                && seller != null
                && !seller.isBlocked()
                && seller.getDeletedAt() == null;
    }

    /**
     * Роль пользователя — ADMIN или MODERATOR.
     * Вспомогательный метод без проверки блокировки/удаления.
     */
    private boolean isStaff(User user) {
        return user.getRole() == RoleType.ADMIN || user.getRole() == RoleType.MODERATOR;
    }

    /**
     * Найти пользователя по email.
     * Вспомогательный метод, чтобы не дублировать users.findByEmail.
     */
    private Optional<User> findUser(String email) {
        return users.findByEmail(email);
    }

    /**
     * Найти картинку по ID.
     * Вспомогательный метод для canManageListingImage / canReadImage.
     */
    private Optional<ListingImage> findImage(Long imageId) {
        return images.findById(imageId);
    }
}