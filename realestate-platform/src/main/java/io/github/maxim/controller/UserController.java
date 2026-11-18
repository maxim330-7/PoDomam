package io.github.maxim.controller;

import java.util.UUID;

import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.ChangePasswordDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.PublicUserDto;
import io.github.maxim.service.UserService;
import io.github.maxim.security.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import io.github.maxim.dto.PageResponse;
import io.github.maxim.util.Pagination;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;
    private final AuthorizationService authorization;

    @Autowired
    public UserController(UserService service, AuthorizationService authorization) {
        this.service = service;
        this.authorization = authorization;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') and @authorization.isAccountWritable(authentication.name)")
    public PageResponse<UserDto> readAll(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size) {
        return service.getAllUsers(Pagination.validatePage(page), Pagination.validateSize(size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name)")
    public UserDto read(@PathVariable UUID id) {
        return service.getUser(id);
    }

    @GetMapping("/{id}/public")
    public PublicUserDto readPublic(@PathVariable UUID id) {
        return service.getPublicUser(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name)")
    public UserDto update(@PathVariable UUID id, @Valid @RequestBody UpdateUserDto dto) {
        return service.update(id, dto);
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name) and @authorization.isAccountWritable(authentication.name)")
    public ResponseEntity<Void> changePassword(@PathVariable UUID id,
                                               @Valid @RequestBody ChangePasswordDto dto) {
        service.changePassword(id, dto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isCurrentUser(#p0, authentication.name)")
    public void delete(@PathVariable UUID id, Authentication authentication) {
        service.deleteUser(id, authorization.getCurrentUserId(authentication.getName()));
    }

    @PutMapping("/{id}/block")
    @PreAuthorize("hasRole('ADMIN') and @authorization.isAccountWritable(authentication.name)")
    public UserDto block(@PathVariable UUID id, Authentication authentication) {
        return service.setBlocked(id, true, authorization.getCurrentUserId(authentication.getName()));
    }

    @PutMapping("/{id}/unblock")
    @PreAuthorize("hasRole('ADMIN') and @authorization.isAccountWritable(authentication.name)")
    public UserDto unblock(@PathVariable UUID id, Authentication authentication) {
        return service.setBlocked(id, false, authorization.getCurrentUserId(authentication.getName()));
    }

}
