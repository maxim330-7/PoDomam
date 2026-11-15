package io.github.maxim.service;

import java.util.UUID;

import io.github.maxim.dto.BlockedUserDto;

import java.util.List;

public interface BlockedUserService {
    BlockedUserDto create(UUID blockedByUserId, UUID blockedUserId);
    BlockedUserDto getBlock(UUID blockedByUserId, UUID blockedUserId);
    List<BlockedUserDto> getAllBlocks();
    List<BlockedUserDto> getBlockedUsersOf(UUID blockedByUserId);      // кого забанил
    List<BlockedUserDto> getBlockersOf(UUID blockedUserId);            // кем забанен
    void deleteBlock(UUID blockedByUserId, UUID blockedUserId);
}
