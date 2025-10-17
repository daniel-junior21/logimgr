package com.logimgr.auth.service;

import com.logimgr.auth.dto.LoginRequest;
import com.logimgr.auth.dto.RegisterRequest;
import com.logimgr.auth.error.exception.NotFoundException;
import com.logimgr.auth.error.exception.UnauthorizedException;
import com.logimgr.auth.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    private UserService userService;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Should call register with success")
    void givenRegisterRequest_whenRegister_thenReturnSuccess() {
        RegisterRequest request = new RegisterRequest("email@email.com", "password", "fullName", User.UserRole.OPERATOR);
        User userMock = new User(
                "id",
                "email@email.com",
                "passwordHash",
                "fullName",
                User.UserRole.OPERATOR,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userService.register(any())).thenReturn(userMock);
        when(tokenService.generateToken(any())).thenReturn("token");

        var response = authService.register(request);

        assertNotNull(response);
        assertEquals("token", response.getToken());
        assertEquals("email@email.com", response.getUser().getEmail());
    }

    @Test
    @DisplayName("Should return exception when receive an invalid RegisterRequest")
    void givenInvalidRegisterRequest_whenRegister_thenReturnException() {
        RegisterRequest request = new RegisterRequest("email@email.com", "password", "fullName", User.UserRole.OPERATOR);

        when(userService.register(any())).thenThrow(new RuntimeException("Error"));
        InternalError exception = assertThrows(InternalError.class, () -> authService.register(request));

        assertEquals("Something went wrong, please contact the support.", exception.getMessage());
        verify(tokenService, never()).generateToken(any());
    }

    @Test
    @DisplayName("Should call login with success")
    void givenLoginRequest_whenLogin_thenReturnSuccess() {
        LoginRequest request = new LoginRequest("email@email.com", "password");
        User userMock = new User(
                "id",
                "email@email.com",
                "passwordHash",
                "fullName",
                User.UserRole.OPERATOR,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userService.findByEmail(any())).thenReturn(Optional.of(userMock));
        when(userService.isValidPassword(any(), any())).thenReturn(true);
        when(tokenService.generateToken(any())).thenReturn("token");

        var response = authService.login(request);

        assertNotNull(response);
        assertEquals("token", response.getToken());
        assertEquals("email@email.com", response.getUser().getEmail());
    }

    @Test
    @DisplayName("Should return NotFoundException when receive an invalid email")
    void givenInvalidEmail_whenLogin_thenReturnNotFoundException() {
        LoginRequest request = new LoginRequest("email@email.com", "password");

        when(userService.findByEmail(any())).thenReturn(Optional.empty());
        NotFoundException exception = assertThrows(NotFoundException.class, () -> authService.login(request));

        assertEquals("Invalid credentials", exception.getMessage());
        verify(userService, never()).isValidPassword(any(), any());
        verify(tokenService, never()).generateToken(any());
    }

    @Test
    @DisplayName("Should return UnauthorizedExceptiopn when receive an invalid password")
    void givenInvalidPassword_whenLogin_thenReturnUnauthorizedException() {
        LoginRequest request = new LoginRequest("email@email.com", "password");
        User userMock = new User(
                "id",
                "email@email.com",
                "passwordHash",
                "fullName",
                User.UserRole.OPERATOR,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userService.findByEmail(any())).thenReturn(Optional.of(userMock));
        when(userService.isValidPassword(any(), any())).thenReturn(false);
        UnauthorizedException exception = assertThrows(UnauthorizedException.class, () -> authService.login(request));

        assertEquals("Invalid credentials", exception.getMessage());
        verify(tokenService, never()).generateToken(any());
    }
}
