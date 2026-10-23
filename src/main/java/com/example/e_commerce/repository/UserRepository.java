package com.example.e_commerce.repository;

import com.example.e_commerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    
    // We need this so Spring Security can find the user by their email when they log in
    Optional<User> findByEmail(String email);
    
}
