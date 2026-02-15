package com.onepiece.user_service.controller;

import com.onepiece.user_service.dto.*;
import com.onepiece.user_service.model.User;
import com.onepiece.user_service.model.UserRole;
import com.onepiece.user_service.service.UserRoleService;
import com.onepiece.user_service.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private UserRoleService userRoleService;

    @InjectMocks
    private UserController userController;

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
    }

    @Test
    void testDeleteUserSuccess() {
        when(userService.getUserById(1)).thenReturn(testUser);
        doNothing().when(userService).deleteUserById(1);

        ResponseEntity<String> result = userController.deleteUser(1);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertTrue(result.getBody().contains("deleted successfully"));
        verify(userService, times(1)).deleteUserById(1);
    }

    @Test
    void testDeleteUserNotFound() {
        when(userService.getUserById(1)).thenReturn(null);

        ResponseEntity<String> result = userController.deleteUser(1);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
    }

    @Test
    void testAssignRoleSuccess() {
        AssignRoleRequest request = new AssignRoleRequest(1, 2);

        UserRole mockUserRole = new UserRole();
        mockUserRole.setUserId(1);
        mockUserRole.setRoleId(2);

        when(userRoleService.assignRoleToUser(1, 2)).thenReturn(mockUserRole);

        ResponseEntity<String> result = userController.assignRole(request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        verify(userRoleService, times(1)).assignRoleToUser(1, 2);
    }
}

