package com.uidai.risk.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class BearerTokenFilter extends OncePerRequestFilter {

    private static final String VALID_TOKEN = "demo-token-with-write:risk_test";
    private static final String REQUIRED_SCOPE = "write:risk_test";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (VALID_TOKEN.equals(token) && token.contains(REQUIRED_SCOPE)) {
                // For demo: partner id can be overridden via header or default
                String partnerId = request.getHeader("X-Partner-Id");
                if (partnerId == null) partnerId = "PARTNER_001";

                var auth = new UsernamePasswordAuthenticationToken(
                        partnerId,
                        null,
                        List.of(new SimpleGrantedAuthority("SCOPE_" + REQUIRED_SCOPE))
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        filterChain.doFilter(request, response);
    }
}