package io.github.maxim.service.serviceimpl;

import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.repository.UserRepository;
import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.dto.mapper.BlockedUserMapper;
import io.github.maxim.entity.BlockedUser;
import io.github.maxim.entity.User;
import io.github.maxim.service.BlockedUserService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BlockedUserServiceImpl implements BlockedUserService {
    private final BlockedUserRepository dao;
    private final BlockedUserMapper mapping;
    private final UserRepository userRepository;

    @Autowired
    public BlockedUserServiceImpl(BlockedUserRepository dao, BlockedUserMapper mapping,
                                  UserRepository userRepository) {
        this.dao = dao;
        this.mapping = mapping;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public BlockedUserDto create(Long blockedByUserId, Long blockedUserId) {
        if (blockedByUserId.equals(blockedUserId)) {
            throw new IllegalArgumentException("A user cannot block themselves");
        }

        User blockedBy = userRepository.findById(blockedByUserId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        User blocked   = userRepository.findById(blockedUserId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        BlockedUser entity = new BlockedUser();
        entity.setId(new BlockedUser.BlockedUserId(blockedByUserId, blockedUserId));
        entity.setBlockedBy(blockedBy);
        entity.setBlocked(blocked);
        entity.setBlockingAt(LocalDateTime.now());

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
