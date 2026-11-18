package io.github.maxim.service;

import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.enums.RoleType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

//Класс тестов: проверяет объявлений.
class ListingStatusPolicyTest {
    private final ListingStatusPolicy policy = new ListingStatusPolicy();

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @ParameterizedTest
    @CsvSource(value = {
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
            "ADMIN,false,DRAFT,MODERATION,false",
            "ADMIN,false,HIDDEN,BLOCKED,true",
            "ADMIN,false,MODERATION,BLOCKED,true",
            "ADMIN,false,BLOCKED,MODERATION,true",
            "NULL,true,DRAFT,MODERATION,false",
            "USER,true,NULL,ACTIVE,false",
            "USER,true,ACTIVE,NULL,false",
            "USER,true,ACTIVE,ACTIVE,false"
    }, nullValues = "NULL")
    void isAllowed_shouldMatchRoleOwnershipAndTransition_whenGivenStatusChange(
            RoleType role, boolean owner, ListingStatusType from, ListingStatusType to, boolean expected) {
        // Arrange
        // Act
        boolean result = policy.isAllowed(role, owner, from, to);

        // Assert
        assertEquals(expected, result);
    }

    //Проверяет успешный сценарий: проверка условия или подсчёт выполняется ожидаемо.
    @ParameterizedTest
    @CsvSource(value = {
            "ACTIVE,BLOCKED,true",
            "MODERATION,DRAFT,true",
            "DRAFT,MODERATION,false",
            "BLOCKED,MODERATION,false",
            "NULL,BLOCKED,true",
            "MODERATION,NULL,false"
    }, nullValues = "NULL")
    void requiresReason_shouldMatchBlockedOrRejectedTransitions_whenGivenStatusChange(
            ListingStatusType from, ListingStatusType to, boolean expected) {
        // Arrange
        // Act
        boolean result = policy.requiresReason(from, to);

        // Assert
        assertEquals(expected, result);
    }
}
