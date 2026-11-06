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

    // Модератор проверяет объявления, но блокировать их может только администратор.
    private static final Map<ListingStatusType, Set<ListingStatusType>> MODERATOR = Map.of(
            MODERATION, Set.of(ACTIVE, DRAFT)  // одобрить или отклонить
    );
    private static final Map<ListingStatusType, Set<ListingStatusType>> ADMIN = Map.of(
            MODERATION, Set.of(ACTIVE, DRAFT, BLOCKED),
            ACTIVE, Set.of(BLOCKED),
            HIDDEN, Set.of(BLOCKED),
            DRAFT, Set.of(BLOCKED),
            BLOCKED, Set.of(MODERATION)
    );

    public boolean isAllowed(RoleType role, boolean isOwner,
                             ListingStatusType from, ListingStatusType to) {
        if (from == null || to == null || from == to) return false;

        if (role == RoleType.ADMIN && ADMIN.getOrDefault(from, Set.of()).contains(to)) return true;
        if (role == RoleType.MODERATOR && MODERATOR.getOrDefault(from, Set.of()).contains(to)) return true;
        return isOwner && OWNER.getOrDefault(from, Set.of()).contains(to);
    }

    /** Для блокировки и отклонения модератор обязан указать причину. */
    public boolean requiresReason(ListingStatusType from, ListingStatusType to) {
        return to == BLOCKED || (from == MODERATION && to == DRAFT);
    }

}
