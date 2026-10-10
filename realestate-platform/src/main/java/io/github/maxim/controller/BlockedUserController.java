package io.github.maxim.controller;

import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.service.BlockedUserService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class BlockedUserController {
    private final BlockedUserService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public BlockedUserController(BlockedUserService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    public String create(BlockedUserDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    public String create(String json) {
        BlockedUserDto dto = jsonHelper.fromJson(json, BlockedUserDto.class);
        return jsonHelper.toJson(service.create(dto));
    }

    public String readAll() {
        return jsonHelper.toJson(service.getAllBlocks());
    }

    public String read(Long blockedByUserId, Long blockedUserId) {
        return jsonHelper.toJson(service.getBlock(blockedByUserId, blockedUserId));
    }

    public String readBlockedByUser(Long blockedByUserId) {
        return jsonHelper.toJson(service.getBlockedUsersOf(blockedByUserId));
    }
    
    public String readBlockersOfUser(Long blockedUserId) {
        return jsonHelper.toJson(service.getBlockersOf(blockedUserId));
    }

    public String delete(Long blockedByUserId, Long blockedUserId) {
        service.deleteBlock(blockedByUserId, blockedUserId);
        return "Deleted block: blockedByUserId=" + blockedByUserId + ", blockedUserId=" + blockedUserId;
    }
}