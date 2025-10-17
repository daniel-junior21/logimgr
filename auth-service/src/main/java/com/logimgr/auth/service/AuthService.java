package com.logimgr.auth.service;

import com.logimgr.auth.dto.AuthResponse;
import com.logimgr.auth.dto.RegisterRequest;
import com.logimgr.auth.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final TokenService tokenService;

    public AuthResponse register(RegisterRequest request) {
        User user = userService.register(request);
        String token = tokenService.generateToken(user.getEmail());

        return new AuthResponse(token, user);
    }
}
