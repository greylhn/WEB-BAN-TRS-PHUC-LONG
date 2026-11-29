package com.phuclong.security;

import com.phuclong.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Wraps the database {@link User} entity for Spring Security authentication & authorization.
 */
public class CustomUserDetails implements UserDetails {

    private final User user;
    private final String roleName;

    public CustomUserDetails(User user) {
        this.user = user;
        this.roleName = user.getRole() != null && user.getRole().getRoleName() != null
                ? user.getRole().getRoleName().trim().toUpperCase()
                : "CUSTOMER";
    }

    public User getUser() {
        return user;
    }

    public String getRoleName() {
        return roleName;
    }

    public String getFullName() {
        return user.getFullName();
    }

    public String getRoleDescription() {
        return user.getRole() != null ? user.getRole().getDescription() : "";
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + roleName));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(user.getIsActive());
    }
}
