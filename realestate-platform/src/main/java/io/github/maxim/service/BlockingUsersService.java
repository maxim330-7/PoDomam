package io.github.maxim.service;

import io.github.maxim.dto.BlockingUsersDto;

import java.util.List;
import java.util.Optional;

public interface BlockingUsersService {
    BlockingUsersDto create(BlockingUsersDto dto);
    Optional<BlockingUsersDto> getBlock(Long userId, Long userBlockId);
    List<BlockingUsersDto> getAllBlocks();
    List<BlockingUsersDto> getBlockedByUser(Long userId);
    List<BlockingUsersDto> getBlockersOfUser(Long userBlockId);
    void deleteBlock(Long userId, Long userBlockId);
}