package io.github.maxim.controller;

import io.github.maxim.dto.UpdateUserDto;
import io.github.maxim.dto.UserDto;
import io.github.maxim.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    @Autowired
    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    @Secured("ROLE_ADMIN")
    public List<UserDto> readAll() {
        return service.getAllUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @authorization.isCurrentUser(#p0, authentication.name)")
    public UserDto read(@PathVariable Long id) {
        return service.getUser(id);
    }

    @PreAuthorize("@authorization.isCurrentUser(#p0, authentication.name)")
    @PutMapping("/{id}")
    public UserDto update(@PathVariable Long id, @RequestBody UpdateUserDto dto) {
        return service.update(id, dto);
    }

    @PreAuthorize("hasRole('ADMIN') or @authorization.isCurrentUser(#p0, authentication.name)")
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteUser(id);
        return "Deleted id = " + id;
    }

    @Secured("ROLE_ADMIN")
    @PutMapping("/{id}/block")
    public UserDto block(@PathVariable Long id) {
        return service.setBlocked(id, true);
    }

    @Secured("ROLE_ADMIN")
    @PutMapping("/{id}/unblock")
    public UserDto unblock(@PathVariable Long id) {
        return service.setBlocked(id, false);
    }
}
