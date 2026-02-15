package com.onepiece.bidding_service.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HeaderAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Read the trusted headers injected by the Gateway
        // These header names must match what you defined in the Gateway's AuthenticationFilter
        String userId = request.getHeader("X-Auth-User-Id");
        String rolesHeader = request.getHeader("X-Auth-User-Roles"); // e.g., "ROLE_ADMIN,ROLE_USER"

        // Check if the headers are present
        if (userId != null && rolesHeader != null) {
            
            // Create a list of authorities from the roles header
            List<SimpleGrantedAuthority> authorities = Arrays.stream(rolesHeader.split(","))
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());

            // Create the Authentication object
            // We trust the userId and roles, so no credentials (password) are needed
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userId,   // The principal can be the userId
                    null,     // No credentials
                    authorities
            );
            
            // Set the Authentication in the SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authToken);
            log.debug("Populated SecurityContext with userId: {}", userId);
        } else {
            // Clear context if headers are missing, just in case
            SecurityContextHolder.clearContext();
            log.debug("No auth headers found. Clearing SecurityContext.");
        }

        filterChain.doFilter(request, response);
    }
}