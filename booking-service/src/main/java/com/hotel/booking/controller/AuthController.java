package com.hotel.booking.controller;

import com.hotel.booking.dto.AuthRequestDTO;
import com.hotel.booking.dto.AuthResponseDTO;
import com.hotel.booking.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller для управления аутентификацией пользователей.
 *
 * Предоставляет эндпоинты для регистрации, логина и refresh token.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Регистрация нового пользователя.
     *
     * Args:
     *     request: AuthRequestDTO с данными пользователя
     *
     * Returns:
     *     ResponseEntity с AuthResponseDTO содержащим токены
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@RequestBody AuthRequestDTO request) {
        AuthResponseDTO response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Логин пользователя.
     *
     * Args:
     *     request: AuthRequestDTO с username и password
     *
     * Returns:
     *     ResponseEntity с AuthResponseDTO содержащим токены
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody AuthRequestDTO request) {
        AuthResponseDTO response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh access token используя refresh token.
     *
     * Args:
     *     refreshToken: Refresh token из заголовка или body
     *
     * Returns:
     *     ResponseEntity с AuthResponseDTO с новым access token
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(
            @RequestParam String refreshToken) {
        AuthResponseDTO response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(response);
    }
}
