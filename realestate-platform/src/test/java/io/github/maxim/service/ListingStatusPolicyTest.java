package io.github.maxim.service;

import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListingStatusPolicyTest {

    private final ListingStatusPolicy policy = new ListingStatusPolicy();

    @ParameterizedTest
    @CsvSource({
            "USER,true,DRAFT,MODERATION,true",
            "USER,true,ACTIVE,HIDDEN,true",
            "USER,true,HIDDEN,ACTIVE,true",
            "USER,false,DRAFT,MODERATION,false",
            "USER,true,MODERATION,ACTIVE,false",
            "USER,true,DRAFT,ACTIVE,false",
            "USER,true,ACTIVE,BLOCKED,false",
            "USER,true,BLOCKED,MODERATION,false",
            "MODERATOR,false,MODERATION,ACTIVE,true",
            "MODERATOR,false,MODERATION,DRAFT,true",
            "MODERATOR,false,ACTIVE,BLOCKED,false",
            "MODERATOR,false,BLOCKED,MODERATION,false",
            "MODERATOR,false,DRAFT,ACTIVE,false",
            "MODERATOR,false,BLOCKED,ACTIVE,false",
            "ADMIN,true,DRAFT,MODERATION,true",
            "ADMIN,false,DRAFT,MODERATION,false",
            "ADMIN,false,HIDDEN,BLOCKED,true",
            "ADMIN,false,MODERATION,BLOCKED,true",
            "ADMIN,false,BLOCKED,MODERATION,true",
    })
    void isAllowed(RoleType role, boolean owner,
                   ListingStatusType from, ListingStatusType to, boolean expected) {
        assertEquals(expected, policy.isAllowed(role, owner, from, to));
    }

    @ParameterizedTest
    @CsvSource({
            "ACTIVE,BLOCKED,true",
            "MODERATION,DRAFT,true",
            "DRAFT,MODERATION,false",
            "BLOCKED,MODERATION,false",
    })
    void requiresReason(ListingStatusType from, ListingStatusType to, boolean expected) {
        assertEquals(expected, policy.requiresReason(from, to));
    }
}
