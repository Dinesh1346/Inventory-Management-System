package com.phegondev.InventoryManagementSystem.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired; // Added Autowired import
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(AuthFilter.class);

    // 1. Field Injection using @Autowired
    @Autowired
    private JwtUtils jwtUtils;

    // 2. Field Injection using @Autowired
    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    // Default no-argument constructor is implicitly used or can be explicitly defined.
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = getTokenFromRequest(request);

        if (token != null) {
            try {
                String email = jwtUtils.getUsernameFromToken(token);
                
                // Only proceed if email is successfully extracted
                if (StringUtils.hasText(email)) {
                    // Note: loadUserByUsername might throw UsernameNotFoundException, handled by the catch block
                    UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

                    if (jwtUtils.isTokenValid(token, userDetails)) {
                        log.info("Token is valid, for user: {}", email);

                        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                        );
                        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        
                        // Set authentication in the Security Context
                        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                    }
                }
            } catch (Exception e) {
                // Log and absorb exceptions during token processing (e.g., expired, malformed JWT, user not found)
                log.error("Authentication failed during token processing: {}", e.getMessage());
                // Crucial: Clear context if a failed token was processed to prevent partial authentication
                SecurityContextHolder.clearContext(); 
            }
        }

        // Always proceed down the filter chain
        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String tokenWithBearer = request.getHeader("Authorization");
        
        // Check for "Bearer " prefix and extract the token
        if (StringUtils.hasText(tokenWithBearer) && tokenWithBearer.startsWith("Bearer ")) {
            return tokenWithBearer.substring(7);
        }
        return null;
    }
}