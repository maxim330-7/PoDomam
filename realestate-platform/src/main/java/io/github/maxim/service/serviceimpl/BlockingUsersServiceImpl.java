package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.BlockingUsersDatabase;
import io.github.maxim.dto.BlockingUsersDto;
import io.github.maxim.dto.mapping.BlockingUsersMapping;
import io.github.maxim.entity.BlockingUsers;
import io.github.maxim.service.BlockingUsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class BlockingUsersServiceImpl implements BlockingUsersService {
    private final BlockingUsersDatabase dao;
    private final BlockingUsersMapping mapping;

    @Autowired
    public BlockingUsersServiceImpl(BlockingUsersDatabase dao, BlockingUsersMapping mapping) {
        this.dao = dao;
        this.mapping = mapping;
    }

    @Override
    public BlockingUsersDto create(BlockingUsersDto dto) {
        if (dto.getUserId().equals(dto.getUserBlockId())) {
            throw new IllegalArgumentException("A user cannot block themselves");
        }

        BlockingUsers entity = mapping.toEntity(dto);
        BlockingUsers saved = dao.save(entity);
        return mapping.toDto(saved);
    }

    @Override
    public Optional<BlockingUsersDto> getBlock(Long userId, Long userBlockId) {
        return dao.findByUserIdAndUserBlockId(userId, userBlockId).map(mapping::toDto);
    }

    @Override
    public List<BlockingUsersDto> getAllBlocks() {
        return dao.findAll().stream().map(mapping::toDto).toList();
    }

    @Override
    public List<BlockingUsersDto> getBlockedByUser(Long userId) {
        return dao.findByUserId(userId).stream().map(mapping::toDto).toList();
    }

    @Override
    public List<BlockingUsersDto> getBlockersOfUser(Long userBlockId) {
        return dao.findByUserBlockId(userBlockId).stream().map(mapping::toDto).toList();
    }

    @Override
    public void deleteBlock(Long userId, Long userBlockId) {
        dao.deleteByUserIdAndUserBlockId(userId, userBlockId);
    }
}