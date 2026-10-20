package io.github.maxim.security;

import io.github.maxim.enums.RoleType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

public class MyUser implements UserDetails {
    private final String email;
    private final String password;
    private final RoleType role;

    public MyUser(String email, String password, RoleType role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }

    @Override public String getUsername() { return this.email; }
    @Override public String getPassword() { return this.password; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}