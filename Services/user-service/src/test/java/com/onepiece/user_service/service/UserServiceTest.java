package com.onepiece.user_service.service;

import com.onepiece.user_service.dto.AllUsersResponseDTO;
import com.onepiece.user_service.dto.UserPaymentDTO;
import com.onepiece.user_service.model.User;
import com.onepiece.user_service.model.UserRole;
import com.onepiece.user_service.repo.UserRepo;
import com.onepiece.user_service.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private UserRoleService userRoleService;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testUser = new User();
        testUser.setUserId(1);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setContact(1234567890L);
        testUser.setCreatedAt(LocalDate.now());
    }

    @Test
    void testLoadUserByUsernameSuccess() {
        when(userRepo.findByUsername("testuser")).thenReturn(testUser);
        when(userRoleService.getUserRoles(1)).thenReturn(Collections.emptyList());

        UserPrincipal result = userService.loadUserByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
    }

    @Test
    void testLoadUserByUsernameNotFound() {
        when(userRepo.findByUsername("unknown")).thenReturn(null);

        assertThrows(UsernameNotFoundException.class,
            () -> userService.loadUserByUsername("unknown"));
    }

    @Test
    void testGetUserById() {
        when(userRepo.findById(1)).thenReturn(Optional.of(testUser));

        User result = userService.getUserById(1);

        assertNotNull(result);
        assertEquals(1, result.getUserId());
        verify(userRepo, times(1)).findById(1);
    }

    @Test
    void testDeleteUserById() {
        when(userRoleService.getUserRoles(1)).thenReturn(Collections.emptyList());
        doNothing().when(userRepo).deleteById(1);

        userService.deleteUserById(1);

        verify(userRepo, times(1)).deleteById(1);
    }

    @Test
    void testGetAllUsers() {
        when(userRepo.findAll()).thenReturn(Collections.singletonList(testUser));
        when(userRoleService.getUserRoles(anyInt())).thenReturn(Collections.emptyList());

        List<AllUsersResponseDTO> result = userService.getAllUsers();

        assertNotNull(result);
        assertEquals(1, result.size());
    }
}

