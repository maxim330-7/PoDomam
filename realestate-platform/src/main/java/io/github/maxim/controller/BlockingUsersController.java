package io.github.maxim.controller;

import io.github.maxim.dto.BlockingUsersDto;
import io.github.maxim.service.BlockingUsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.NoSuchElementException;

@Component
public class BlockingUsersController {
    private final BlockingUsersService service;
    private final ObjectMapper objectMapper;

    @Autowired
    public BlockingUsersController(BlockingUsersService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    public String create(BlockingUsersDto dto) {
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String create(String json) {
        BlockingUsersDto dto = objectMapper.readValue(json, BlockingUsersDto.class);
        return objectMapper.writeValueAsString(service.create(dto));
    }

    public String readAll() {
        return objectMapper.writeValueAsString(service.getAllBlocks());
    }

    public String read(Long userId, Long userBlockId) {
        return objectMapper.writeValueAsString(service.getBlock(userId, userBlockId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Block not found: userId=" + userId + ", userBlockId=" + userBlockId)));
    }

    public String readBlockedByUser(Long userId) {
        return objectMapper.writeValueAsString(service.getBlockedByUser(userId));
    }

    public String readBlockersOfUser(Long userBlockId) {
        return objectMapper.writeValueAsString(service.getBlockersOfUser(userBlockId));
    }

    public String delete(Long userId, Long userBlockId) {
        service.deleteBlock(userId, userBlockId);
        return "Deleted block: userId=" + userId + ", userBlockId=" + userBlockId;
    }
}