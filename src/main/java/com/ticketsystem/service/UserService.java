package com.ticketsystem.service;

import com.ticketsystem.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    List<UserResponse> getTechnicians();
    void toggleUserEnabled(Long id);
}
