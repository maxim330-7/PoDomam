package io.github.maxim.controller;

import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.dto.PublicUserDto;
import io.github.maxim.service.SoftDeleteService;
import io.github.maxim.service.UserService;
import io.github.maxim.security.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;
    private final AuthorizationService authorization;
    private final SoftDeleteService softDeleteService;

    @Autowired
    public UserController(UserService service,
                          AuthorizationService authorization,
                          SoftDeleteService softDeleteService) {
        this.service = service;
        this.authorization = authorization;
        this.softDeleteService = softDeleteService;
    }

    @GetMapping
    @Secured("ROLE_ADMIN")
    public List<UserDto> readAll() {
        return service.getAllUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name)")
    public UserDto read(@PathVariable Long id) {
        return service.getUser(id);
    }

    @GetMapping("/{id}/public")
    public PublicUserDto readPublic(@PathVariable Long id) {
        return service.getPublicUser(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name)")
    public UserDto update(@PathVariable Long id, @Valid @RequestBody UpdateUserDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isCurrentUser(#p0, authentication.name)")
    public void delete(@PathVariable Long id, Authentication authentication) {
        service.deleteUser(id, authorization.getCurrentUserId(authentication.getName()));
    }

    @PutMapping("/{id}/block")
    @Secured("ROLE_ADMIN")
    public UserDto block(@PathVariable Long id, Authentication authentication) {
        return service.setBlocked(id, true, authorization.getCurrentUserId(authentication.getName()));
    }

    @PutMapping("/{id}/unblock")
    @Secured("ROLE_ADMIN")
    public UserDto unblock(@PathVariable Long id, Authentication authentication) {
        return service.setBlocked(id, false, authorization.getCurrentUserId(authentication.getName()));
    }

    @PostMapping("/{id}/restore")
    @Secured("ROLE_ADMIN")
    public void restore(@PathVariable Long id, Authentication authentication) {
        softDeleteService.restoreUser(id, authorization.getCurrentUserId(authentication.getName()));
    }
}
