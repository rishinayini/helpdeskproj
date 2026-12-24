package com.company.helpdesk.dto;

import java.time.LocalDateTime;

import com.company.helpdesk.entity.User;
import com.company.helpdesk.enums.UserRole;

public record UserResponse(Long id, String name, String email, UserRole role, LocalDateTime createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getRole(), user.getCreatedAt());
    }
}