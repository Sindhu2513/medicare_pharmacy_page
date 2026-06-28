package com.medicare.auth.service;

import com.medicare.auth.client.UserClient;
import com.medicare.auth.dto.AuthRequest;
import com.medicare.auth.dto.AuthResponse;
import com.medicare.auth.dto.RegisterRequest;
import com.medicare.auth.entity.User;
import com.medicare.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserClient userClient;

    @InjectMocks
    private AuthService authService;
    @BeforeEach
    public void setup() {
        // Inject secret values for JWT generation
        ReflectionTestUtils.setField(authService, "secret", "9a4f2c8d3b7a1e5f8g0h2i4k6l8m0n2o4p6q8r0s2t4u6v8w0x2y4z6a8b0c2d4e");
        ReflectionTestUtils.setField(authService, "expirationTime", 86400000L);
    }

    @Test
    public void testLogin_Success() {
        // Arrange
        AuthRequest request = new AuthRequest("customer@medicare.com", "password123");
        User mockUser = User.builder()
                .id(1L)
                .email("customer@medicare.com")
                .password("hashed_password")
                .role("CUSTOMER")
                .isActive(true)
                .build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches(request.getPassword(), mockUser.getPassword())).thenReturn(true);

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals("customer@medicare.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());
        assertNotNull(response.getToken());
        verify(userRepository, times(1)).findByEmail(request.getEmail());
    }

    @Test
    public void testLogin_InvalidCredentials() {
        // Arrange
        AuthRequest request = new AuthRequest("customer@medicare.com", "wrong_password");
        User mockUser = User.builder()
                .id(1L)
                .email("customer@medicare.com")
                .password("hashed_password")
                .role("CUSTOMER")
                .isActive(true)
                .build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches(request.getPassword(), mockUser.getPassword())).thenReturn(false);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            authService.login(request);
        });

        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    public void testRegister_Success() {
        // Arrange
        RegisterRequest request = RegisterRequest.builder()
                .email("newuser@medicare.com")
                .password("password123")
                .role("CUSTOMER")
                .firstName("John")
                .lastName("Doe")
                .phone("9876543210")
                .build();

        User savedUser = User.builder()
                .id(10L)
                .email("newuser@medicare.com")
                .role("CUSTOMER")
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("hashed_password");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userClient.createProfile(any())).thenReturn(ResponseEntity.ok("Profile created"));

        // Act
        String result = authService.register(request);

        // Assert
        assertEquals("User registered successfully!", result);
        verify(userRepository, times(1)).save(any(User.class));
        verify(userClient, times(1)).createProfile(any());
    }
}
