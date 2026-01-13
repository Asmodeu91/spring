package com.hotel.booking.service;

import com.hotel.booking.dto.AuthRequestDTO;
import com.hotel.booking.dto.AuthResponseDTO;
import com.hotel.booking.dto.UserDTO;
import com.hotel.booking.entity.User;

public interface AuthService {

    AuthResponseDTO register(AuthRequestDTO request);

    AuthResponseDTO login(AuthRequestDTO request);

    AuthResponseDTO refreshToken(String refreshToken);

    void logout(String token);

    UserDTO getCurrentUser(String username);
    
    UserDTO getUserById(Long id);

    UserDTO getUserByUsername(String username);

    java.util.List<UserDTO> getAllUsers();

    UserDTO updateUser(Long id, UserDTO userDTO);

    void deleteUser(Long id);

    UserDTO updateUserProfile(String username, UserDTO userDTO);

    boolean validateToken(String token);

    String getUsernameFromToken(String token);

    String validateTokenAndGetUsername();

    UserDTO changeUserRole(Long userId, String role);

    UserDTO activateUser(Long userId);

    UserDTO deactivateUser(Long userId);

    void resetPassword(Long userId, String newPassword);
}