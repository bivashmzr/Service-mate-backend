package com.servicesmate.servicemate_backend.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.Collections;
import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    // ✅ THE FIX: Tell this filter to completely ignore public routes
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        // Return true (skip filter) for these specific paths
        return path.startsWith("/api/services")
                || path.startsWith("/api/categories")
                || path.startsWith("/api/admin")
                || path.startsWith("/api/auth"); // Don't forget auth for login/register!
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String authorizationHeader = request.getHeader("Authorization");

        // ✅ TRUTH SERUM: Print the incoming request
        System.out.println("--- NEW REQUEST TO: " + request.getRequestURI() + " ---");
        System.out.println("Authorization Header: " + authorizationHeader);

        String email = null;
        String jwt = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            try {
                email = jwtUtil.extractUsername(jwt);
                System.out.println("✅ Extracted Email: " + email);
            } catch (Exception e) {
                // ✅ TRUTH SERUM: Print the exact reason the token failed
                System.out.println("❌ JWT ERROR: " + e.getMessage());
            }
        } else {
            System.out.println("⚠️ No Bearer token found in request.");
        }

        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (jwtUtil.validateToken(jwt, email)) {
                System.out.println("✅ Token is VALID! Authenticating user...");

                // ✅ THE FIX IS HERE: We replaced 'new ArrayList<>()' with the ROLE_USER authority!
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } else {
                System.out.println("❌ Token validation FAILED!");
            }
        }

        filterChain.doFilter(request, response);
    }
}