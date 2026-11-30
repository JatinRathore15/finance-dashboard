package com.finance.filter;


import com.finance.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getRequestURI();

        if (path.contains("/swagger-ui") ||
                path.contains("/v3/api-docs") ||
                path.contains("/auth")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = extractTokenFromRequest(request);


        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {

                String email = jwtUtils.extractEmail(token);


                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // Step 5: Validate the token (signature + expiry + username match)
                if (jwtUtils.isTokenValid(token, userDetails)) {

                    // Step 6: Build an authentication token with granted authorities
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,                          // no credentials needed post-auth
                                    userDetails.getAuthorities()   // e.g. [ROLE_ADMIN]
                            );


                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );


                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }

            } catch (Exception ex) {

                log.warn("JWT processing failed for [{}]: {}",
                        request.getRequestURI(), ex.getMessage());
            }
        }


        filterChain.doFilter(request, response);
    }


    private String extractTokenFromRequest(HttpServletRequest request) {
        String header = request.getHeader("Authorization");

        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7); // strip "Bearer " prefix (7 characters)
        }

        return null;
    }
}