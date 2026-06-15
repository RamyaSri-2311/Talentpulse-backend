package com.talentpulse.dto;

import com.talentpulse.entity.Role;
import com.talentpulse.entity.User;
import com.talentpulse.entity.UserStatus;

public record UserDto(
        Long userId,
        Long employeeId,
        String name,
        String email,
        String phone,
        Role role,
        UserStatus status
) {
    public static UserDto from(User u) {
        return new UserDto(u.getUserId(), u.getEmployeeId(), u.getName(),
                u.getEmail(), u.getPhone(), u.getRole(), u.getStatus());
    }
}
