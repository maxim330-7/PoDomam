package io.github.maxim.service;

import io.github.maxim.dto.BlockedUserDto;

import java.util.List;

public interface BlockedUserService {
    BlockedUserDto create(Long blockedByUserId, Long blockedUserId);
    BlockedUserDto getBlock(Long blockedByUserId, Long blockedUserId);
    List<BlockedUserDto> getAllBlocks();
    List<BlockedUserDto> getBlockedUsersOf(Long blockedByUserId);      // кого забанил
    List<BlockedUserDto> getBlockersOf(Long blockedUserId);            // кем забанен
    void deleteBlock(Long blockedByUserId, Long blockedUserId);
}
