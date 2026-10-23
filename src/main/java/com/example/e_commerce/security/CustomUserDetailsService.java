package com.example.e_commerce.security;

import com.example.e_commerce.model.User;
import com.example.e_commerce.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Senior Dev Note:
 * This is the bridge between Spring Security and our Database.
 * When the JwtAuthenticationFilter (or login endpoint) asks Spring to find a user by their email,
 * Spring calls the loadUserByUsername method in this class.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. Fetch the user from the database using the email (which acts as the username)
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
        
        // 2. Wrap our Database User in the CustomUserDetails wrapper so Spring Security can read it
        return new CustomUserDetails(user);
    }
}
