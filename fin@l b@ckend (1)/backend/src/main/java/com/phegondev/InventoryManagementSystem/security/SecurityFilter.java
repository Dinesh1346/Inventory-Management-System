package com.phegondev.InventoryManagementSystem.security;

import com.phegondev.InventoryManagementSystem.exceptions.CustomAccessDeniedHandler;
import com.phegondev.InventoryManagementSystem.exceptions.CustomAuthenticationEntryPoint;
// Removed: import lombok.RequiredArgsConstructor;
// Removed: import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityFilter {

    // 1. Standard SLF4J Logger
    private static final Logger log = LoggerFactory.getLogger(SecurityFilter.class);

    // 2. Field Injection using @Autowired (Replaces final fields and @RequiredArgsConstructor)
    @Autowired
    private AuthFilter authFilter;

    @Autowired
	private CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @Autowired
    private CustomAccessDeniedHandler customAccessDeniedHandler;
    
    // 3. Removed the explicit constructor. Spring will use the default no-arg constructor
    // and inject dependencies via the @Autowired fields.


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception{
        
        log.info("Configuring security filter chain...");

        httpSecurity.csrf(AbstractHttpConfigurer::disable)
                // Enables CORS configuration provided by CorsConfig
                .cors(Customizer.withDefaults()) 
                
                // Configures custom handlers for security exceptions
                .exceptionHandling(exception -> exception
                        .accessDeniedHandler(customAccessDeniedHandler) // For 403 Forbidden (AuthZ failure)
                        .authenticationEntryPoint(customAuthenticationEntryPoint) // For 401 Unauthorized (AuthN failure)
                )
                
                // Defines authorization rules
                .authorizeHttpRequests(request -> request
                        // Allows public access to the authentication API endpoints
                        .requestMatchers("/api/auth/**").permitAll() 
                        // Requires authentication for all other requests
                        .anyRequest().authenticated()
                )
                
                // Sets the session policy to STATELESS (required for JWT/Token-based authentication)
                .sessionManagement(manager -> manager.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                // Adds the custom JWT filter before the standard Spring authentication filter
                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);
        
        return httpSecurity.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        // Uses the industry-standard BCrypt algorithm for password hashing
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        // Exposes the AuthenticationManager bean, necessary for handling login (authentication) requests
        return authenticationConfiguration.getAuthenticationManager();
    }
}