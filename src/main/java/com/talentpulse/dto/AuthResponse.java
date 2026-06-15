package com.talentpulse.dto;

import com.talentpulse.entity.Role;

public record AuthResponse(
        String token,
        Long userId,
        Long employeeId,
        String name,
        String email,
        Role role
) {
}
