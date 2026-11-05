package io.github.maxim.controller;

import java.util.UUID;

import io.github.maxim.dto.BlockedUserDto;
import io.github.maxim.service.BlockedUserService;
import io.github.maxim.security.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/blocked-users")
public class BlockedUserController {

    private final BlockedUserService service;
    private final AuthorizationService authorization;

    @Autowired
    public BlockedUserController(BlockedUserService service, AuthorizationService authorization) {
        this.service = service;
        this.authorization = authorization;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated() and @authorization.isAccountNotDeleted(authentication.name)")
    @ResponseStatus(HttpStatus.CREATED)
    public BlockedUserDto create(@Valid  @RequestBody BlockedUserDto dto, Authentication authentication) {
        UUID currentUserId = authorization.getCurrentUserId(authentication.getName());
        return service.create(currentUserId, dto.getBlockedUserId());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<BlockedUserDto> readAll() {
        return service.getAllBlocks();
    }

    @GetMapping("/blocked-by/{blockedByUserId}/blocked/{blockedUserId}")
    @PreAuthorize("@authorization.isBlockInitiator(#p0, authentication.name)")
    public BlockedUserDto read(@PathVariable UUID blockedByUserId, @PathVariable UUID blockedUserId) {
        return service.getBlock(blockedByUserId, blockedUserId);
    }

    @GetMapping("/by-user/{blockedByUserId}")
    @PreAuthorize("@authorization.isBlockInitiator(#p0, authentication.name)")
    public List<BlockedUserDto> readBlockedByUser(@PathVariable UUID blockedByUserId) {
        return service.getBlockedUsersOf(blockedByUserId);
    }

    @GetMapping("/of-user/{blockedUserId}")
    @PreAuthorize("@authorization.isBlockedUser(#p0, authentication.name)")
    public List<BlockedUserDto> readBlockersOfUser(@PathVariable UUID blockedUserId) {
        return service.getBlockersOf(blockedUserId);
    }

    @DeleteMapping("/blocked-by/{blockedByUserId}/blocked/{blockedUserId}")
    @PreAuthorize("@authorization.isBlockInitiator(#p0, authentication.name)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID blockedByUserId, @PathVariable UUID blockedUserId) {
        service.deleteBlock(blockedByUserId, blockedUserId);
    }
}
