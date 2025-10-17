package com.logimgr.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.logimgr.auth.dto.AuthResponse;
import com.logimgr.auth.dto.LoginRequest;
import com.logimgr.auth.dto.RegisterRequest;
import com.logimgr.auth.dto.UserResponse;
import com.logimgr.auth.model.User;
import com.logimgr.auth.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {
    private static final String REST_REGISTER_URI = "/api/auth/register";
    private static final String REST_LOGIN_URI = "/api/auth/login";

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
    }

    @Test
    @DisplayName("Should call register with success")
    void givenRegisterRequest_whenRegister_thenReturnSuccess() throws Exception {
        RegisterRequest request = new RegisterRequest("email@email.com", "password", "fullName", User.UserRole.OPERATOR);

        AuthResponse mockResponse = new AuthResponse(
                "token",
                "Bearer",
                new UserResponse(
                        "id",
                        "email@email.com",
                        "fullName",
                        User.UserRole.OPERATOR
                )
        );

        when(authService.register(any())).thenReturn(mockResponse);

        mockMvc.perform(post(REST_REGISTER_URI)
                    .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"))
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.user.id").value("id"))
                .andExpect(jsonPath("$.user.email").value("email@email.com"))
                .andExpect(jsonPath("$.user.fullName").value("fullName"))
                .andExpect(jsonPath("$.user.role").value("OPERATOR"));
    }

    @Test
    @DisplayName("Should call login with success")
    void givenLoginRequest_whenLogin_thenReturnSuccess() throws Exception {
        LoginRequest request = new LoginRequest("email@email.com", "password");

        AuthResponse mockResponse = new AuthResponse(
                "token",
                "Bearer",
                new UserResponse(
                        "id",
                        "email@email.com",
                        "fullName",
                        User.UserRole.OPERATOR
                )
        );

        when(authService.login(any())).thenReturn(mockResponse);

        mockMvc.perform(post(REST_LOGIN_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"))
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.user.id").value("id"))
                .andExpect(jsonPath("$.user.email").value("email@email.com"))
                .andExpect(jsonPath("$.user.fullName").value("fullName"))
                .andExpect(jsonPath("$.user.role").value("OPERATOR"));
    }
}
