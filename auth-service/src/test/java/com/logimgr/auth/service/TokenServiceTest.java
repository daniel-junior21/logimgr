package com.logimgr.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
public class TokenServiceTest {
    private final String jwtSecret = "supersecretkeytouseonunittests12345";
    private final long jwtExpiration = 1000 * 60 * 60;
    private TokenService tokenService;

    @BeforeEach
    void setUp() throws Exception {
        tokenService = new TokenService();

        setField(tokenService, "jwtSecret", jwtSecret);
        setField(tokenService, "jwtExpiration", jwtExpiration);
    }

    @Test
    void testGenerateToken() {
        String username = "testuser";

        String token = tokenService.generateToken(username);
        assertNotNull(token);
    }


    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = TokenService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
