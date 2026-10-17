package io.github.maxim.controller;

import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.service.BlockedUserService;
import io.github.maxim.util.JsonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/blocked-users")
public class BlockedUserController {
    private final BlockedUserService service;
    private final JsonHelper jsonHelper;

    @Autowired
    public BlockedUserController(BlockedUserService service, JsonHelper jsonHelper) {
        this.service = service;
        this.jsonHelper = jsonHelper;
    }

    @PostMapping
    public String create(@RequestBody BlockedUserDto dto) {
        return jsonHelper.toJson(service.create(dto));
    }

    @GetMapping
    public String readAll() {
        return jsonHelper.toJson(service.getAllBlocks());
    }

    @GetMapping("/blocked-by/{blockedByUserId}/blocked/{blockedUserId}")
    public String read(@PathVariable Long blockedByUserId,@PathVariable Long blockedUserId) {
        return jsonHelper.toJson(service.getBlock(blockedByUserId, blockedUserId));
    }

    @GetMapping("/by-user/{blockedByUserId}")
    public String readBlockedByUser(@PathVariable Long blockedByUserId) {
        return jsonHelper.toJson(service.getBlockedUsersOf(blockedByUserId));
    }

    @GetMapping("/of-user/{blockedUserId}")
    public String readBlockersOfUser(@PathVariable Long blockedUserId) {
        return jsonHelper.toJson(service.getBlockersOf(blockedUserId));
    }

    @DeleteMapping("/blocked-by/{blockedByUserId}/blocked/{blockedUserId}")
    public String delete(@PathVariable Long blockedByUserId, @PathVariable Long blockedUserId) {
        service.deleteBlock(blockedByUserId, blockedUserId);
        return "Deleted block: blockedByUserId=" + blockedByUserId + ", blockedUserId=" + blockedUserId;
    }
}