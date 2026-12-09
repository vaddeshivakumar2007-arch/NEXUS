package com.nexus.backend.service;

import com.nexus.backend.dto.AuthResponse;
import com.nexus.backend.dto.LoginRequest;
import com.nexus.backend.dto.RegisterRequest;
import com.nexus.backend.entity.User;
import com.nexus.backend.exception.DuplicateResourceException;
import com.nexus.backend.exception.UnauthorizedException;
import com.nexus.backend.repository.UserRepository;
import com.nexus.backend.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtUtils);
    }

    @Test
    @DisplayName("1. User registration succeeds and issues JWT without returning password")
    void testRegistrationSuccess() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("cyber_analyst");
        request.setEmail("analyst@nexus.security");
        request.setPassword("P@ssword123!");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("$2a$10$hashedPasswordBytes");

        User savedUser = new User();
        savedUser.setId(10L);
        savedUser.setUsername(request.getUsername());
        savedUser.setEmail(request.getEmail());
        savedUser.setRole("ROLE_USER");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(jwtUtils.generateToken(anyString(), anyString(), any())).thenReturn("mocked.jwt.token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("mocked.jwt.token", response.getToken());
        assertEquals("analyst@nexus.security", response.getEmail());
        assertEquals("cyber_analyst", response.getUsername());
        assertEquals(10L, response.getId());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("2. Registration rejects duplicate email with DuplicateResourceException")
    void testRegistrationDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("new_user");
        request.setEmail("existing@nexus.security");
        request.setPassword("P@ssword123!");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("3. Registration rejects duplicate username with DuplicateResourceException")
    void testRegistrationDuplicateUsername() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("existing_user");
        request.setEmail("new@nexus.security");
        request.setPassword("P@ssword123!");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(request.getUsername())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("4. User login succeeds with correct credentials and returns JWT")
    void testLoginSuccess() {
        LoginRequest request = new LoginRequest();
        request.setEmail("analyst@nexus.security");
        request.setPassword("CorrectPassword123!");

        User mockUser = new User();
        mockUser.setId(5L);
        mockUser.setEmail("analyst@nexus.security");
        mockUser.setUsername("analyst");
        mockUser.setPassword("$2a$10$hashedPasswordBytes");
        mockUser.setRole("ROLE_USER");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches(request.getPassword(), mockUser.getPassword())).thenReturn(true);
        when(jwtUtils.generateToken(mockUser.getEmail(), mockUser.getRole(), mockUser.getId()))
                .thenReturn("valid.session.jwt");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("valid.session.jwt", response.getToken());
        assertEquals("analyst@nexus.security", response.getEmail());
    }

    @Test
    @DisplayName("5. Login rejects non-existent email with UnauthorizedException")
    void testLoginUnknownEmail() {
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@nexus.security");
        request.setPassword("Password123!");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class, () -> authService.login(request));
    }

    @Test
    @DisplayName("6. Login rejects incorrect password with UnauthorizedException")
    void testLoginIncorrectPassword() {
        LoginRequest request = new LoginRequest();
        request.setEmail("analyst@nexus.security");
        request.setPassword("WrongPassword!");

        User mockUser = new User();
        mockUser.setEmail("analyst@nexus.security");
        mockUser.setPassword("$2a$10$hashedPasswordBytes");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches(request.getPassword(), mockUser.getPassword())).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> authService.login(request));
    }
}
