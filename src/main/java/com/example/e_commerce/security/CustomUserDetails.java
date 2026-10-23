package com.example.e_commerce.security;

import com.example.e_commerce.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Senior Dev Note:
 * We COULD make our model.User class implement UserDetails directly.
 * But we don't want to pollute our Database Entity with Spring Security methods.
 * So instead, we create this "Wrapper" class. It takes our User, and translates it 
 * into a language that Spring Security understands (UserDetails).
 */
public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    // Spring Security needs to know the user's roles (e.g. USER, ADMIN).
    // For now, we will just give everyone a generic "ROLE_USER" authority.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
    }

    // Spring Security uses this for the password check during login.
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    // We use email as the username for login.
    @Override
    public String getUsername() {
        return user.getEmail();
    }

    // These 4 boolean methods allow you to lock accounts, expire passwords, etc.
    // For most apps, we just return true to say the account is active and fine.
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    // A helper method if we ever need to get the real User object out of the wrapper
    public User getUser() {
        return this.user;
    }
}
