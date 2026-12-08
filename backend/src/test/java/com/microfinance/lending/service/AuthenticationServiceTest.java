package com.microfinance.lending.service;

import com.microfinance.lending.dto.AuthRequest;
import com.microfinance.lending.dto.AuthResponse;
import com.microfinance.lending.dto.RegisterRequest;
import com.microfinance.lending.dto.TokenRefreshRequest;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.enums.Role;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthenticationManager authenticationManager;

    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        // Dummy UserRepository implementation (in-memory) to avoid Mockito on Java 25
        userRepository = new FakeUserRepository();
        passwordEncoder = new BCryptPasswordEncoder();
        
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", "testSecretKeyWhichNeedsToBeVeryLongForHS512AlgorithmToWorkProperlyInTests");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);
        ReflectionTestUtils.setField(jwtService, "refreshExpiration", 86400000L);

        authenticationManager = authentication -> authentication; // Dummy manager

        authenticationService = new AuthenticationService(
                userRepository, passwordEncoder, jwtService, authenticationManager
        );
    }

    @Test
    void register_success() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setPassword("password");
        request.setName("Test User");
        request.setRole(Role.BORROWER);

        AuthResponse response = authenticationService.register(request);

        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
        assertEquals("testuser", response.getUsername());
        assertEquals("BORROWER", response.getRole());

        assertTrue(userRepository.existsByUsername("testuser"));
        User savedUser = userRepository.findByUsername("testuser").get();
        assertEquals("testuser", savedUser.getUsername());
        assertTrue(passwordEncoder.matches("password", savedUser.getPasswordHash()));
        assertTrue(savedUser.isActive());
    }

    @Test
    void register_duplicateUsername_throwsException() {
        User existing = new User();
        existing.setUsername("duplicate");
        userRepository.save(existing);
        
        RegisterRequest request = new RegisterRequest();
        request.setUsername("duplicate");

        assertThrows(IllegalArgumentException.class, () -> authenticationService.register(request));
    }

    @Test
    void login_success() {
        AuthRequest request = new AuthRequest("testuser", "password");
        User user = new User();
        user.setUsername("testuser");
        user.setRole(Role.ADMIN);
        user.setActive(true);

        userRepository.save(user);

        AuthResponse response = authenticationService.login(request);

        assertNotNull(response);
        assertNotNull(response.getAccessToken());
    }
    
    @Test
    void login_disabledUser_throwsException() {
        AuthRequest request = new AuthRequest("testuser", "password");
        User user = new User();
        user.setUsername("testuser");
        user.setActive(false);

        userRepository.save(user);

        assertThrows(IllegalStateException.class, () -> authenticationService.login(request));
    }

    @Test
    void refreshToken_success() {
        TokenRefreshRequest request = new TokenRefreshRequest("validRefreshToken");
        User user = new User();
        user.setUsername("testuser");
        user.setRole(Role.BORROWER);
        user.setActive(true);

        userRepository.save(user);
        String validRefreshToken = jwtService.generateRefreshToken(user);
        TokenRefreshRequest refreshRequest = new TokenRefreshRequest(validRefreshToken);

        AuthResponse response = authenticationService.refreshToken(refreshRequest);

        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertEquals(validRefreshToken, response.getRefreshToken());
    }
    
    // Fake repository implementation to avoid Mockito proxy issues on Java 25
    static class FakeUserRepository implements UserRepository {
        private final java.util.Map<String, User> store = new java.util.HashMap<>();
        
        @Override
        public Optional<User> findByUsername(String username) {
            return Optional.ofNullable(store.get(username));
        }
        
        @Override
        public boolean existsByUsername(String username) {
            return store.containsKey(username);
        }
        
        @Override
        public <S extends User> S save(S entity) {
            store.put(entity.getUsername(), entity);
            return entity;
        }
        
        // Unimplemented methods
        @Override public void flush() {}
        @Override public <S extends User> S saveAndFlush(S entity) { return null; }
        @Override public <S extends User> java.util.List<S> saveAllAndFlush(Iterable<S> entities) { return null; }
        @Override public void deleteAllInBatch(Iterable<User> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<java.util.UUID> ids) {}
        @Override public void deleteAllInBatch() {}
        @Override public User getOne(java.util.UUID id) { return null; }
        @Override public User getById(java.util.UUID id) { return null; }
        @Override public User getReferenceById(java.util.UUID id) { return null; }
        @Override public <S extends User> java.util.List<S> findAll(org.springframework.data.domain.Example<S> example) { return null; }
        @Override public <S extends User> java.util.List<S> findAll(org.springframework.data.domain.Example<S> example, org.springframework.data.domain.Sort sort) { return null; }
        @Override public <S extends User> java.util.List<S> saveAll(Iterable<S> entities) { return null; }
        @Override public java.util.List<User> findAll() { return null; }
        @Override public java.util.List<User> findAllById(Iterable<java.util.UUID> ids) { return null; }
        @Override public java.util.List<User> findAll(org.springframework.data.domain.Sort sort) { return null; }
        @Override public org.springframework.data.domain.Page<User> findAll(org.springframework.data.domain.Pageable pageable) { return null; }
        @Override public Optional<User> findById(java.util.UUID id) { return null; }
        @Override public boolean existsById(java.util.UUID id) { return false; }
        @Override public long count() { return 0; }
        @Override public void deleteById(java.util.UUID id) {}
        @Override public void delete(User entity) {}
        @Override public void deleteAllById(Iterable<? extends java.util.UUID> ids) {}
        @Override public void deleteAll(Iterable<? extends User> entities) {}
        @Override public void deleteAll() {}
        @Override public <S extends User> Optional<S> findOne(org.springframework.data.domain.Example<S> example) { return null; }
        @Override public <S extends User> org.springframework.data.domain.Page<S> findAll(org.springframework.data.domain.Example<S> example, org.springframework.data.domain.Pageable pageable) { return null; }
        @Override public <S extends User> long count(org.springframework.data.domain.Example<S> example) { return 0; }
        @Override public <S extends User> boolean exists(org.springframework.data.domain.Example<S> example) { return false; }
        @Override public <S extends User, R> R findBy(org.springframework.data.domain.Example<S> example, java.util.function.Function<org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
    }
}
