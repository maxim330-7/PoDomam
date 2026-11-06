package io.github.maxim.controller;

import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.service.BlockedUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/blocked-users")
public class BlockedUserController {

    private final BlockedUserService service;

    @Autowired
    public BlockedUserController(BlockedUserService service) {
        this.service = service;
    }

    @PostMapping
    public BlockedUserDto create(@RequestBody BlockedUserDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<BlockedUserDto> readAll() {
        return service.getAllBlocks();
    }

    @GetMapping("/blocked-by/{blockedByUserId}/blocked/{blockedUserId}")
    public BlockedUserDto read(@PathVariable Long blockedByUserId, @PathVariable Long blockedUserId) {
        return service.getBlock(blockedByUserId, blockedUserId);
    }

    @GetMapping("/by-user/{blockedByUserId}")
    public List<BlockedUserDto> readBlockedByUser(@PathVariable Long blockedByUserId) {
        return service.getBlockedUsersOf(blockedByUserId);
    }

    @GetMapping("/of-user/{blockedUserId}")
    public List<BlockedUserDto> readBlockersOfUser(@PathVariable Long blockedUserId) {
        return service.getBlockersOf(blockedUserId);
    }

    @DeleteMapping("/blocked-by/{blockedByUserId}/blocked/{blockedUserId}")
    public String delete(@PathVariable Long blockedByUserId, @PathVariable Long blockedUserId) {
        service.deleteBlock(blockedByUserId, blockedUserId);
        return "Deleted block: blockedByUserId=" + blockedByUserId + ", blockedUserId=" + blockedUserId;
    }
}