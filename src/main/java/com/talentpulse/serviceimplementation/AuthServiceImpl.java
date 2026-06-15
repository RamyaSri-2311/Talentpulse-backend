package com.talentpulse.serviceimplementation;

import com.talentpulse.common.BadRequestException;
import com.talentpulse.config.JwtService;
import com.talentpulse.dto.AuthResponse;
import com.talentpulse.dto.LoginRequest;
import com.talentpulse.dto.RegisterRequest;
import com.talentpulse.entity.User;
import com.talentpulse.entity.UserStatus;
import com.talentpulse.repository.UserRepository;
import com.talentpulse.service.AuthService;
import com.talentpulse.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditService auditService;

    @Override
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new BadRequestException("Email is already registered");
        }
        User user = User.builder()
                .name(req.name())
                .email(req.email())
                .phone(req.phone())
                .role(req.role())
                .employeeId(req.employeeId())
                .passwordHash(passwordEncoder.encode(req.password()))
                .status(UserStatus.ACTIVE)
                .build();
        user = userRepository.save(user);
        auditService.record(user.getUserId(), "REGISTER", "IAM");
        return buildResponse(user);
    }

    @Override
    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));
        auditService.record(user.getUserId(), "LOGIN", "IAM");
        return buildResponse(user);
    }

    private AuthResponse buildResponse(User user) {
        String token = jwtService.generateToken(user, Map.of(
                "role", user.getRole().name(),
                "userId", user.getUserId(),
                "name", user.getName()));
        return new AuthResponse(token, user.getUserId(), user.getEmployeeId(),
                user.getName(), user.getEmail(), user.getRole());
    }
}
