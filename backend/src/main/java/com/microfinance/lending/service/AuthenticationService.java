package com.microfinance.lending.service;

import com.microfinance.lending.dto.AuthRequest;
import com.microfinance.lending.dto.AuthResponse;
import com.microfinance.lending.dto.RegisterRequest;
import com.microfinance.lending.dto.TokenRefreshRequest;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthenticationService(UserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService,
                                 AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setRole(request.getRole());
        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile());
        user.setActive(true);

        userRepository.save(user);
        
        return createAuthResponse(user);
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
                
        if (!user.isActive()) {
            throw new IllegalStateException("User is disabled");
        }

        return createAuthResponse(user);
    }

    public AuthResponse refreshToken(TokenRefreshRequest request) {
        String refreshToken = request.getRefreshToken();
        String username = jwtService.extractUsername(refreshToken);
        
        if (username != null) {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
                    
            if (jwtService.isTokenValid(refreshToken, user) && user.isActive()) {
                String accessToken = jwtService.generateToken(user);
                return new AuthResponse(
                    accessToken,
                    refreshToken, // keep the same refresh token until it expires
                    3600,
                    user.getUsername(),
                    user.getRole().name()
                );
            }
        }
        throw new IllegalArgumentException("Invalid refresh token");
    }
    
    private AuthResponse createAuthResponse(User user) {
        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        return new AuthResponse(
            accessToken,
            refreshToken,
            3600, // Hardcoded for response representation, actual expiry is in token
            user.getUsername(),
            user.getRole().name()
        );
    }
}
