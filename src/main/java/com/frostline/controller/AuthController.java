package com.frostline.controller;

import com.frostline.entity.Customer;
import com.frostline.entity.User;
import com.frostline.repository.CustomerRepository;
import com.frostline.repository.UserRepository;
import com.frostline.security.JwtUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserDetailsService    userDetailsService;
    private final JwtUtil               jwtUtil;
    private final UserRepository        userRepository;
    private final CustomerRepository    customerRepository;
    private final PasswordEncoder       passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        try {
            authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body("Invalid email or password");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(req.getEmail());
        String token = jwtUtil.generateToken(userDetails);
        User user = userRepository.findByEmail(req.getEmail()).orElseThrow();

        // For customer users, return their customerId so the frontend knows who they are
        Long customerId = user.getCustomer() != null ? user.getCustomer().getId() : null;

        return ResponseEntity.ok(new LoginResponse(token, user.getRole().name(), user.getId(), customerId));
    }

    // Admin creates a portal login for a customer
    @PostMapping("/register-customer")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registerCustomer(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            return ResponseEntity.badRequest().body("Email already in use");
        }

        User.UserBuilder builder = User.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(User.Role.CUSTOMER)
                .active(true);

        // Link to customer record if customerId provided
        if (req.getCustomerId() != null) {
            Customer customer = customerRepository.findById(req.getCustomerId())
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
            builder.customer(customer);
        }

        userRepository.save(builder.build());
        return ResponseEntity.ok("Customer login created successfully");
    }

    // ── DTOs ──────────────────────────────────────────────────────────
    @Data
    static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data
    static class RegisterRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
        private Long customerId;
    }

    record LoginResponse(String token, String role, Long userId, Long customerId) {}
}
