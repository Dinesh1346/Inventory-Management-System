package com.phegondev.InventoryManagementSystem.security;

import com.phegondev.InventoryManagementSystem.entity.User;
import com.phegondev.InventoryManagementSystem.repository.UserRepository;
// Removed: import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired; // Added Autowired import
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
// Removed @RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    // 1. Field Injection (Replaces final field and @RequiredArgsConstructor)
    @Autowired
    private UserRepository userRepository;

    // 2. Removed redundant constructor

	@Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        
        // Fetch user by email. If not found, throw the REQUIRED Spring Security exception.
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

        // Return the AuthUser wrapper using the simple constructor (Builder removed)
        return new AuthUser(user);
    }
}