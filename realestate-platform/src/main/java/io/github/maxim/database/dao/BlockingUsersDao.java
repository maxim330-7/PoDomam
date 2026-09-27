package io.github.maxim.database.dao;

import io.github.maxim.database.BlockingUsersDatabase;
import io.github.maxim.entity.BlockingUsers;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class BlockingUsersDao implements BlockingUsersDatabase {
    private final Map<String, BlockingUsers> blockingMap = new HashMap<>();

    public BlockingUsersDao() {
        save(BlockingUsers.builder().userId(1L).userBlockId(2L).build());
        save(BlockingUsers.builder().userId(1L).userBlockId(3L).build());
    }

    private String key(Long userId, Long userBlockId) {
        return userId + ":" + userBlockId;
    }

    @Override
    public BlockingUsers save(BlockingUsers entity) {
        blockingMap.put(key(entity.getUserId(), entity.getUserBlockId()), entity);
        return entity;
    }

    @Override
    public Optional<BlockingUsers> findByUserIdAndUserBlockId(Long userId, Long userBlockId) {
        return Optional.ofNullable(blockingMap.get(key(userId, userBlockId)));
    }

    @Override
    public List<BlockingUsers> findAll() {
        return new ArrayList<>(blockingMap.values());
    }

    @Override
    public List<BlockingUsers> findByUserId(Long userId) {
        return blockingMap.values().stream()
                .filter(b -> b.getUserId().equals(userId))
                .toList();
    }

    @Override
    public List<BlockingUsers> findByUserBlockId(Long userBlockId) {
        return blockingMap.values().stream()
                .filter(b -> b.getUserBlockId().equals(userBlockId))
                .toList();
    }

    @Override
    public void deleteByUserIdAndUserBlockId(Long userId, Long userBlockId) {
        blockingMap.remove(key(userId, userBlockId));
    }
}