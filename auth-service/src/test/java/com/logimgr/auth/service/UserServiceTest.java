package com.logimgr.auth.service;

import com.logimgr.auth.dto.RegisterRequest;
import com.logimgr.auth.model.User;
import com.logimgr.auth.repositories.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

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

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.save(any())).thenReturn(userMock);

        var response = userService.register(request);

        assertNotNull(response);
        assertEquals("email@email.com", response.getEmail());
        assertEquals("fullName", response.getFullName());
        assertNotEquals(response.getPasswordHash(), request.getPassword());
    }

    @Test
    @DisplayName("Should return exception when receive an email previously used")
    void givenUsedEmail_whenRegister_thenReturnException() {
        RegisterRequest request = new RegisterRequest("email@email.com", "password", "fullName", User.UserRole.OPERATOR);

        when(userRepository.existsByEmail(any())).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.register(request));

        assertEquals("This email is already used.", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should find user by email with success")
    void givenValidEmail_whenFindByEmail_thenReturnSuccess() {
        String email = "email@email.com";
        User userMock = new User(
                "id",
                "email@email.com",
                "passwordHash",
                "fullName",
                User.UserRole.OPERATOR,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userRepository.findByEmail(any())).thenReturn(Optional.of(userMock));

        var response = userService.findByEmail(email);

        assertNotNull(response);
        assertEquals(email, response.get().getEmail());
    }

    @Test
    @DisplayName("Should verify password with success")
    void givenValidPassword_whenValidPassword_thenReturnSuccess() {
        String password = "123456";
        String hashPassword = "oiu2oe7aondasd12dsa=";

        when(passwordEncoder.matches(any(), any())).thenReturn(true);

        var response = userService.isValidPassword(password, hashPassword);

        assertTrue(response);
    }
}
