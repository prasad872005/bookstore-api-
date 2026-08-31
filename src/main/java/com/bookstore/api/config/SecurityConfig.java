package com.bookstore.api.config;

import com.bookstore.api.entity.User;
import com.bookstore.api.repository.UserRepository;
import com.bookstore.api.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            UserRepository userRepository) {

        return username -> {

            User user = userRepository
                    .findByEmail(username)
                    .orElseThrow(() ->
                            new UsernameNotFoundException(
                                    "User not found: " + username
                            )
                    );

            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getEmail())
                    .password(user.getPassword())
                    .roles(user.getRole())
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .formLogin(form -> form.disable())

            .httpBasic(basic -> basic.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Public endpoints
                .requestMatchers(
    "/api/register",
    "/api/login",
    "/api/books",
    "/api/books/**",

    "/swagger-ui/**",
    "/swagger-ui.html",
    "/v3/api-docs/**"
).permitAll()

                // Admin endpoint
                .requestMatchers("/api/admin")
                .hasRole("ADMIN")

                // Customer endpoint
                .requestMatchers("/api/customer")
                .hasRole("CUSTOMER")

                // Admin can see all orders
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/orders"
                ).hasRole("ADMIN")

                // Admin can update order status
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/orders/**"
                ).hasRole("ADMIN")

                // Admin can delete orders
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/orders/**"
                ).hasRole("ADMIN")

                // Customer can create orders
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/orders"
                ).hasRole("CUSTOMER")

                // Customer can view specific orders
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/orders/**"
                ).hasRole("CUSTOMER")

                // Everything else requires authentication
                .anyRequest()
                .authenticated()
            );

        http.addFilterBefore(
            jwtAuthenticationFilter,
            UsernamePasswordAuthenticationFilter.class
        );

        return http.build();
    }
}