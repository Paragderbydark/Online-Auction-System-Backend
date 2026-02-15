package com.onepiece.user_service.service;

import com.onepiece.user_service.dto.*;
import com.onepiece.user_service.exception.*;
import com.onepiece.user_service.mapper.UserMapper;
import com.onepiece.user_service.model.User;
import com.onepiece.user_service.repo.UserRepo;
import com.onepiece.user_service.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private UserRoleService userRoleService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtService;

    @Mock
    private UserService userService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private RegisterRequestDTO registerRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testUser = new User();
        testUser.setUserId(1);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("Password123");

        registerRequest = new RegisterRequestDTO();
        registerRequest.setUsername("testuser");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("Password123");
    }

    @Test
    void testRegisterSuccess() {
        when(userRepo.findByUsername(anyString())).thenReturn(null);
        when(userRepo.findByEmail(anyString())).thenReturn(null);
        when(userMapper.toEntity(any())).thenReturn(testUser);
        when(userRepo.save(any())).thenReturn(testUser);
        when(userRoleService.getUserRoles(anyInt())).thenReturn(Collections.emptyList());

        RegisterResponseDTO response = RegisterResponseDTO.builder()
                .userId(1).username("testuser").build();
        when(userMapper.toRegisterResponseDTO(any(), anyList())).thenReturn(response);

        RegisterResponseDTO result = authService.register(registerRequest);

        assertNotNull(result);
        verify(userRepo, times(1)).save(any());
    }

    @Test
    void testRegisterUserAlreadyExists() {
        when(userRepo.findByUsername(anyString())).thenReturn(testUser);

        assertThrows(UserAlreadyExistsException.class,
            () -> authService.register(registerRequest));
    }
}

