package io.github.maxim.database;

import io.github.maxim.entity.BlockingUsers;

import java.util.List;
import java.util.Optional;

public interface BlockingUsersDatabase {
    BlockingUsers save(BlockingUsers entity);
    Optional<BlockingUsers> findByUserIdAndUserBlockId(Long userId, Long userBlockId);
    List<BlockingUsers> findAll();
    List<BlockingUsers> findByUserId(Long userId);       // кого заблокировал этот пользователь
    List<BlockingUsers> findByUserBlockId(Long userBlockId); // кем заблокирован этот пользователь
    void deleteByUserIdAndUserBlockId(Long userId, Long userBlockId);
}