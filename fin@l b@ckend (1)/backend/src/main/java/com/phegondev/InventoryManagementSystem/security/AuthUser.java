package com.phegondev.InventoryManagementSystem.security;

import com.phegondev.InventoryManagementSystem.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class AuthUser implements UserDetails {

    private User user;

    // No-args constructor
    public AuthUser() {}

    // All-args constructor
    public AuthUser(User user) {
        this.user = user;
    }

    // Getter and setter
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    // Builder class
    public static class Builder {
        private User user;

        public Builder user(User user) {
            this.user = user;
            return this;
        }

        public AuthUser build() {
            return new AuthUser(user);
        }
    }

    // Static method to start building
    public static Builder builder() {
        return new Builder();
    }

    // UserDetails interface methods
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(user.getRole().name()));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // or customize based on your logic
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // or customize based on your logic
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // or customize based on your logic
    }

    @Override
    public boolean isEnabled() {
        return true; // or customize based on your logic
    }
}
