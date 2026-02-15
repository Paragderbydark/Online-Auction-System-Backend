package com.onepiece.user_service.controller;

import com.onepiece.user_service.dto.*;
import com.onepiece.user_service.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterSuccess() {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername("testuser");
        request.setEmail("test@example.com");

        RegisterResponseDTO response = RegisterResponseDTO.builder()
                .userId(1).username("testuser")
                .email("test@example.com")
                .roles(Arrays.asList("BUYER")).build();

        when(authService.register(any())).thenReturn(response);

        ResponseEntity<?> result = authController.register(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) result.getBody();
        assertTrue((Boolean) body.get("success"));
        verify(authService, times(1)).register(any());
    }

    @Test
    void testLoginSuccess() {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername("testuser");
        request.setPassword("password123");

        LoginResponseDTO response = LoginResponseDTO.builder()
                .token("jwt-token").username("testuser")
                .userId(1).build();

        when(authService.login(any())).thenReturn(response);

        ResponseEntity<?> result = authController.login(request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(authService, times(1)).login(any());
    }
}

