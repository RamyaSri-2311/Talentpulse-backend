package com.talentpulse.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.talentpulse.dto.UserDto;
import com.talentpulse.entity.Role;
import com.talentpulse.entity.UserStatus;
import com.talentpulse.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HRBP')")
    public List<UserDto> all() {
        return userService.findAll().stream().map(UserDto::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HRBP')")
    public UserDto byId(@PathVariable Long id) {
        return UserDto.from(userService.findById(id));
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasAnyRole('ADMIN','HRBP','MANAGER')")
    public List<UserDto> byRole(@PathVariable Role role) {
        return userService.findByRole(role).stream().map(UserDto::from).toList();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto updateStatus(@PathVariable Long id, @RequestParam UserStatus status) {
        return UserDto.from(userService.updateStatus(id, status));
    }
}
