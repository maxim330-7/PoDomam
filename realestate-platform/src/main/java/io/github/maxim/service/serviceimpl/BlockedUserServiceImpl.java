package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.BlockedUserRepository;
import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.dto.mapper.BlockedUserMapper;
import io.github.maxim.entity.BlockedUser;
import io.github.maxim.service.BlockedUserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BlockedUserServiceImpl implements BlockedUserService {
    private final BlockedUserRepository dao;
    private final BlockedUserMapper mapping;

    @Autowired
    public BlockedUserServiceImpl(BlockedUserRepository dao, BlockedUserMapper mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    @Transactional
    public BlockedUserDto create(BlockedUserDto dto) {
        if (dto.getBlockedByUserId().equals(dto.getBlockedUserId())) {
            throw new IllegalArgumentException("A user cannot block themselves");
        }

        BlockedUser entity = mapping.toEntity(dto);
        BlockedUser saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public BlockedUserDto getBlock(Long blockedByUserId, Long blockedUserId) {
        return dao.findByBlockedByUserIdAndBlockedUserId(blockedByUserId, blockedUserId)
                .map(mapping::toDto)
                .orElseThrow(() -> new NoSuchElementException(
                        "Block not found: blockedByUserId=" + blockedByUserId
                                + ", blockedUserId=" + blockedUserId));
    }

    @Override
    @Transactional
    public List<BlockedUserDto> getAllBlocks() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public List<BlockedUserDto> getBlockedUsersOf(Long blockedByUserId) {
        return dao.findByBlockedByUserId(blockedByUserId).stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public List<BlockedUserDto> getBlockersOf(Long blockedUserId) {
        return dao.findBlockersOf(blockedUserId).stream().map(mapping::toDto).toList();
    }

    @Override
    @Transactional
    public void deleteBlock(Long blockedByUserId, Long blockedUserId) {
        dao.deleteByBlockedByUserIdAndBlockedUserId(blockedByUserId, blockedUserId);
    }
}