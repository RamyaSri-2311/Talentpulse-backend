package com.talentpulse.service;

import com.talentpulse.dto.AuthResponse;
import com.talentpulse.dto.LoginRequest;
import com.talentpulse.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest req);

    AuthResponse login(LoginRequest req);
}
