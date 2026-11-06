package io.github.maxim.service.serviceimpl;

import java.util.UUID;
import io.github.maxim.repository.GenericDao;
import io.github.maxim.exception.ApiException;
import org.springframework.http.HttpStatus;

import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.dto.mapper.BlockedUserMapper;
import io.github.maxim.entity.BlockedUser;
import io.github.maxim.entity.User;
import io.github.maxim.service.BlockedUserService;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BlockedUserServiceImpl implements BlockedUserService {
    private final BlockedUserRepository dao;
    private final BlockedUserMapper mapping;
    private final GenericDao<BlockedUser, BlockedUser.BlockedUserId> blockDao;
    private final GenericDao<User, UUID> userDao;
    private final Logger logger;

    @Autowired
    public BlockedUserServiceImpl(BlockedUserRepository dao, GenericDao<BlockedUser, BlockedUser.BlockedUserId> blockDao,
                                  GenericDao<User, UUID> userDao, BlockedUserMapper mapping, Logger logger) {
        this.dao = dao;
        this.blockDao = blockDao;
        this.userDao = userDao;
        this.mapping = mapping;
        this.logger = logger;
    }

    @Override
    @Transactional
    public BlockedUserDto create(UUID blockedByUserId, UUID blockedUserId) {
        if (blockedByUserId.equals(blockedUserId)) {
            logger.warn("User tried to block themselves: userId={}", blockedByUserId);
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "A user cannot block themselves");
        }

        User blockedBy = userDao.find(blockedByUserId);
        if (blockedBy == null) {
                    logger.warn("User not found for blocking (initiator): userId={}", blockedByUserId);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found");
        }
        User blocked = userDao.find(blockedUserId);
        if (blocked == null) {
                    logger.warn("User not found for blocking (target): userId={}", blockedUserId);
                    throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found");
        }

        BlockedUser entity = new BlockedUser();
        entity.setId(new BlockedUser.BlockedUserId(blockedByUserId, blockedUserId));
        entity.setBlockedBy(blockedBy);
        entity.setBlocked(blocked);
        entity.setBlockingAt(LocalDateTime.now());

        BlockedUser saved = blockDao.save(entity);
        logger.info("User blocked: blockedBy={}, blockedUser={}",
                blockedByUserId, blockedUserId);
        return mapping.toDto(saved);
    }

    @Override
    @Transactional
    public BlockedUserDto getBlock(UUID blockedByUserId, UUID blockedUserId) {
        return dao.findByBlockedByUserIdAndBlockedUserId(blockedByUserId, blockedUserId)
                .map(mapping::toDto)
                .orElseThrow(() -> {
                    logger.warn("Block not found: blockedByUserId={}, blockedUserId={}",
                            blockedByUserId, blockedUserId);
                    return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", 
                            "Block not found: blockedByUserId=" + blockedByUserId
                                    + ", blockedUserId=" + blockedUserId);
                });
    }

    @Override
    @Transactional
    public List<BlockedUserDto> getAllBlocks() {
        List<BlockedUserDto> blocks = blockDao.findAll().stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} blocks (all)", blocks.size());
        return blocks;
    }

    @Override
    @Transactional
    public List<BlockedUserDto> getBlockedUsersOf(UUID blockedByUserId) {
        List<BlockedUserDto> users = dao.findByBlockedByUserId(blockedByUserId).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} blocked users by user: blockedByUserId={}", users.size(), blockedByUserId);
        return users;
    }

    @Override
    @Transactional
    public List<BlockedUserDto> getBlockersOf(UUID blockedUserId) {
        List<BlockedUserDto> users = dao.findBlockersOf(blockedUserId).stream().map(mapping::toDto).toList();
        logger.debug("Fetched {} blockers for user: blockedUserId={}", users.size(), blockedUserId);
        return users;
    }

    @Override
    @Transactional
    public void deleteBlock(UUID blockedByUserId, UUID blockedUserId) {
        dao.deleteByBlockedByUserIdAndBlockedUserId(blockedByUserId, blockedUserId);
        logger.info("User unblocked: blockedBy={}, blockedUser={}",
                blockedByUserId, blockedUserId);
    }
}
