package com.example.Kirana_Store;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
@EnableAsync // Required for your multithreaded EmailService
public class SecurityConfig {

    // Injecting values from application.properties
    @Value("${kirana.security.header-name}")
    private String apiHeaderName;

    @Value("${kirana.security.valid-key}")
    private String apiValidKey;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF for REST APIs
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll() // Allow registration/login without auth
                .anyRequest().authenticated()               // Protect all other endpoints
            )
            // Add the ApiKeyFilter BEFORE the standard username/password filter
            .addFilterBefore(new ApiKeyFilter(apiHeaderName, apiValidKey), 
                             UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    @Bean
    public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() {
        return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
    }
}