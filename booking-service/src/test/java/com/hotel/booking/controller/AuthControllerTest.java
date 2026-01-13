package com.hotel.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.booking.dto.AuthRequestDTO;
import com.hotel.booking.dto.AuthResponseDTO;
import com.hotel.booking.dto.UserDTO;
import com.hotel.booking.exception.ResourceNotFoundException;
import com.hotel.booking.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AuthController.
 *
 * Tests cover:
 * - User registration
 * - User login with JWT token generation
 * - Authorization errors
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("AuthController Integration Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    private AuthRequestDTO loginRequest;
    private UserDTO registerRequest;
    private AuthResponseDTO loginResponse;

    @BeforeEach
    void setUp() {
        loginRequest = AuthRequestDTO.builder()
                .username("testuser")
                .password("Password123!")
                .build();

        registerRequest = UserDTO.builder()
                .username("testuser")
                .email("test@example.com")
                .build();

        loginResponse = AuthResponseDTO.builder()
                .accessToken("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
                .refreshToken("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
                .username("testuser")
                .email("test@example.com")
                .role("USER")
                .tokenType("Bearer")
                .expiresIn(3600)
                .build();
    }

    @Test
    @DisplayName("Should login successfully with valid credentials")
    void testLoginSuccess() throws Exception {
        // Given
        when(authService.login(any(AuthRequestDTO.class)))
                .thenReturn(loginResponse);

        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists());
    }

    @Test
    @DisplayName("Should return 401 for invalid credentials")
    void testLoginWithInvalidCredentials() throws Exception {
        // Given
        when(authService.login(any(AuthRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Invalid credentials"));

        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should register user successfully")
    void testRegisterSuccess() throws Exception {
        // Given
        UserDTO responseDto = UserDTO.builder()
                .username("testuser")
                .email("test@example.com")
                .build();
        when(authService.register(any(AuthRequestDTO.class)))
                .thenReturn(AuthResponseDTO.builder()
                        .username("testuser")
                        .email("test@example.com")
                        .build());

        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should return 400 for duplicate username")
    void testRegisterWithDuplicateUsername() throws Exception {
        // Given
        when(authService.register(any(AuthRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Username already exists"));

        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 for missing required fields")
    void testRegisterWithMissingFields() throws Exception {
        // Given
        AuthRequestDTO incompleteRequest = AuthRequestDTO.builder()
                .username("testuser")
                // missing password
                .build();

        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(incompleteRequest)))
                .andExpect(status().isBadRequest());
    }
}
