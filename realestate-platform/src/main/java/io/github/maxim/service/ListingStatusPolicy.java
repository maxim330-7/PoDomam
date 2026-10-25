package io.github.maxim.service;

import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

import static io.github.maxim.enums.ListingStatusType.ACTIVE;
import static io.github.maxim.enums.ListingStatusType.BLOCKED;
import static io.github.maxim.enums.ListingStatusType.DRAFT;
import static io.github.maxim.enums.ListingStatusType.HIDDEN;
import static io.github.maxim.enums.ListingStatusType.MODERATION;

@Component
public class ListingStatusPolicy {

    // что может владелец объявления
    private static final Map<ListingStatusType, Set<ListingStatusType>> OWNER = Map.of(
            DRAFT,  Set.of(MODERATION),   // отправить на модерацию
            ACTIVE, Set.of(HIDDEN),       // скрыть
            HIDDEN, Set.of(ACTIVE)        // вернуть в выдачу
    );

    // что может модератор или админ (плюс "любой статус -> BLOCKED", см. isAllowed)
    private static final Map<ListingStatusType, Set<ListingStatusType>> STAFF = Map.of(
            MODERATION, Set.of(ACTIVE, DRAFT),  // одобрить или отклонить
            BLOCKED,    Set.of(MODERATION)      // разблокировать: через повторную модерацию
    );

    public boolean isAllowed(RoleType role, boolean isOwner,
                             ListingStatusType from, ListingStatusType to) {
        if (from == null || to == null || from == to) return false;

        if (isStaff(role)) {
            if (to == BLOCKED) return true;
            if (STAFF.getOrDefault(from, Set.of()).contains(to)) return true;
        }
        return isOwner && OWNER.getOrDefault(from, Set.of()).contains(to);
    }

    /** Для блокировки и отклонения модератор обязан указать причину. */
    public boolean requiresReason(ListingStatusType from, ListingStatusType to) {
        return to == BLOCKED || (from == MODERATION && to == DRAFT);
    }

    private boolean isStaff(RoleType role) {
        return role == RoleType.ADMIN || role == RoleType.MODERATOR;
    }
}