package io.github.maxim.repository;

import io.github.maxim.entity.BlockedUser;

import java.util.List;
import java.util.Optional;

public interface BlockedUserRepository {
    BlockedUser save(BlockedUser entity);
    Optional<BlockedUser> findByBlockedByUserIdAndBlockedUserId(Long blockedByUserId, Long blockedUserId);
    List<BlockedUser> findAll();
    List<BlockedUser> findByBlockedByUserId(Long blockedByUserId);     // кого забанил этот
    List<BlockedUser> findBlockersOf(Long blockedUserId);              // кем забанен этот
    void deleteByBlockedByUserIdAndBlockedUserId(Long blockedByUserId, Long blockedUserId);
}