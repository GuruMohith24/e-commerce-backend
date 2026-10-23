package com.example.e_commerce.security;

import com.example.e_commerce.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Senior Dev Note:
 * This is our "Security Guard". 
 * It extends OncePerRequestFilter, meaning it runs exactly once for every single API request.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService; // We will build this next!

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Look for the "Authorization" header in the incoming request
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail; 

        // 2. If there's no header, or it doesn't start with "Bearer ", this request has no VIP pass.
        // We just let it continue. If the endpoint requires auth, Spring Security will block it later.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. The header looks like "Bearer eyJhbGciOiJIUz...", so we skip the first 7 characters to get the actual token.
        jwt = authHeader.substring(7);
        
        // 4. Use our JwtUtil to extract who this token belongs to.
        userEmail = jwtUtil.extractUsername(jwt);

        // 5. If we found an email, and the user isn't already logged into the current SecurityContext...
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            // 6. Fetch the user's actual details from our Database (we will implement this part next)
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // 7. Verify the token hasn't expired and actually belongs to this database user
            if (jwtUtil.isTokenValid(jwt, userDetails.getUsername())) {
                
                // 8. The token is valid! Create a Spring Security authentication object.
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
                
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // 9. Put the authentication object into the SecurityContext.
                // Now, Spring knows exactly who is making this request for the rest of the application lifecycle.
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        // 10. Pass the request to the next filter in the chain
        filterChain.doFilter(request, response);
    }
}
