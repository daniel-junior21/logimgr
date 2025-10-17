package com.logimgr.auth.service;

import com.logimgr.auth.dto.AuthResponse;
import com.logimgr.auth.dto.LoginRequest;
import com.logimgr.auth.dto.RegisterRequest;
import com.logimgr.auth.error.exception.NotFoundException;
import com.logimgr.auth.error.exception.UnauthorizedException;
import com.logimgr.auth.model.User;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserService userService;
    private final TokenService tokenService;

    public AuthResponse register(RegisterRequest request) {
        try {
            log.info("Starting user registration - email: {}, role: {}", request.getEmail(), request.getRole());

            User user = userService.register(request);
            String token = tokenService.generateToken(user.getEmail());

            log.info("User registered with success - userId: {}, and token generated successfully", user.getId());

            return new AuthResponse(token, user);
        } catch (Exception e) {
            throw new InternalError("Something went wrong, please contact the support.");
        }
    }

    public AuthResponse login(LoginRequest request) {
        try {
            User user = userService.findByEmail(request.getEmail())
                    .orElseThrow(() -> {
                        log.warn("Login failed - user not found: {}", request.getEmail());
                        return new NotFoundException("Invalid credentials");
                    });

            if(!userService.isValidPassword(request.getPassword(), user.getPasswordHash())) {
                log.warn("Invalid password attempt: {}", request.getEmail());
                throw new UnauthorizedException("Invalid credentials");
            }

            String token = tokenService.generateToken(user.getEmail());

            log.info("Login success - userId: {}, and token generated successfully", user.getId());

            return new AuthResponse(token, user);
        } catch (Exception e) {
            log.error("Login failed - error: {}", e.getMessage(), e);
            throw e;
        }
    }
}
