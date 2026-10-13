package io.github.maxim.database.dao;

import io.github.maxim.database.BlockedUserRepository;
import io.github.maxim.entity.BlockedUser;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class BlockedUserRepositoryJpaImpl implements BlockedUserRepository {
    private final Map<String, BlockedUser> blockingMap = new HashMap<>();

    public BlockedUserRepositoryJpaImpl() {

    }

    private String key(Long blockedByUserId, Long blockedUserId) {
        return blockedByUserId + ":" + blockedUserId;
    }

    @Override
    public BlockedUser save(BlockedUser entity) {
        blockingMap.put(key(entity.getBlockedByUserId(), entity.getBlockedUserId()), entity);
        return entity;
    }

    @Override
    public Optional<BlockedUser> findByBlockedByUserIdAndBlockedUserId(Long blockedByUserId, Long blockedUserId) {
        return Optional.ofNullable(blockingMap.get(key(blockedByUserId, blockedUserId)));
    }

    @Override
    public List<BlockedUser> findAll() {
        return new ArrayList<>(blockingMap.values());
    }

    @Override
    public List<BlockedUser> findByBlockedByUserId(Long blockedByUserId) {
        return blockingMap.values().stream()
                .filter(b -> b.getBlockedByUserId().equals(blockedByUserId))
                .toList();
    }

    @Override
    public List<BlockedUser> findBlockersOf(Long blockedUserId) {
        return blockingMap.values().stream()
                .filter(b -> b.getBlockedUserId().equals(blockedUserId))
                .toList();
    }

    @Override
    public void deleteByBlockedByUserIdAndBlockedUserId(Long blockedByUserId, Long blockedUserId) {
        blockingMap.remove(key(blockedByUserId, blockedUserId));
    }
}