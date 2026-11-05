package io.github.maxim.repository;

import java.util.UUID;

import io.github.maxim.entity.BlockedUser;

import java.util.List;
import java.util.Optional;

public interface BlockedUserRepository {
    BlockedUser save(BlockedUser entity);
    Optional<BlockedUser> findByBlockedByUserIdAndBlockedUserId(UUID blockedByUserId, UUID blockedUserId);
    List<BlockedUser> findAll();
    List<BlockedUser> findByBlockedByUserId(UUID blockedByUserId);     // кого забанил этот
    List<BlockedUser> findBlockersOf(UUID blockedUserId);              // кем забанен этот
    void deleteByBlockedByUserIdAndBlockedUserId(UUID blockedByUserId, UUID blockedUserId);
}