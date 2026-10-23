package com.example.e_commerce.controller;

import com.example.e_commerce.dto.AuthRequest;
import com.example.e_commerce.dto.AuthResponse;
import com.example.e_commerce.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Senior Dev Note:
 * This is the Front Desk of our hotel.
 * Anyone can walk in here without a VIP pass to request one.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // The AuthenticationManager is Spring's default class for checking passwords
    private final AuthenticationManager authenticationManager;
    // We need our JwtUtil to print the VIP pass (token) if the password is correct
    private final JwtUtil jwtUtil;
    private final com.example.e_commerce.service.UserService userService;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, com.example.e_commerce.service.UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
        try {
            // 1. Tell Spring to check the email and password against the database.
            // If they are wrong, this line throws a BadCredentialsException!
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            // 2. If we reach here, the password was correct! Generate the token.
            String token = jwtUtil.generateToken(request.getEmail());

            // 3. Send the token back to the user in a nice JSON format.
            return ResponseEntity.ok(new AuthResponse(token, request.getEmail(), "Login successful"));

        } catch (BadCredentialsException e) {
            // 4. If the password was wrong, return a 401 Unauthorized status.
            return ResponseEntity.status(401).body("Invalid email or password");
        }
    }

    // We can just use the existing UserRequest DTO from your project for registration
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody com.example.e_commerce.dto.UserRequest request) {
        // We just call the UserService you already wrote! 
        com.example.e_commerce.dto.UserResponse newUser = userService.createUser(request);
        return ResponseEntity.ok(newUser);
    }
}
