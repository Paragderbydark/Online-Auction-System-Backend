package com.onepiece.user_service.service;

import com.onepiece.user_service.model.UserRole;
import com.onepiece.user_service.repo.UserRoleRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UserRoleServiceTest {

    @Mock
    private UserRoleRepo userRoleRepo;

    @InjectMocks
    private UserRoleService userRoleService;

    private UserRole testUserRole;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testUserRole = new UserRole();
        testUserRole.setUserId(1);
        testUserRole.setRoleId(1);
        testUserRole.setCreatedAt(LocalDate.now());
        testUserRole.setUpdatedAt(LocalDate.now());
        testUserRole.setVersion(1);
    }

    @Test
    void testAssignRoleToUserSuccess() {
        when(userRoleRepo.existsByUserIdAndRoleId(1, 1)).thenReturn(false);
        when(userRoleRepo.save(any())).thenReturn(testUserRole);

        UserRole result = userRoleService.assignRoleToUser(1, 1);

        assertNotNull(result);
        assertEquals(1, result.getUserId());
        verify(userRoleRepo, times(1)).save(any());
    }

    @Test
    void testAssignRoleToUserAlreadyExists() {
        when(userRoleRepo.existsByUserIdAndRoleId(1, 1)).thenReturn(true);

        assertThrows(RuntimeException.class,
            () -> userRoleService.assignRoleToUser(1, 1));
    }

    @Test
    void testAssignBuyerRole() {
        when(userRoleRepo.existsByUserIdAndRoleId(1, 1)).thenReturn(false);
        when(userRoleRepo.save(any())).thenReturn(testUserRole);

        UserRole result = userRoleService.assignBuyerRole(1);

        assertNotNull(result);
        verify(userRoleRepo, times(1)).save(any());
    }

    @Test
    void testAssignSellerRole() {
        when(userRoleRepo.existsByUserIdAndRoleId(1, 2)).thenReturn(false);
        when(userRoleRepo.save(any())).thenReturn(testUserRole);

        UserRole result = userRoleService.assignSellerRole(1);

        assertNotNull(result);
    }

    @Test
    void testGetUserRoles() {
        when(userRoleRepo.findByUserId(1)).thenReturn(Collections.singletonList(testUserRole));

        List<UserRole> result = userRoleService.getUserRoles(1);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testHasRole() {
        when(userRoleRepo.existsByUserIdAndRoleId(1, 1)).thenReturn(true);

        boolean result = userRoleService.hasRole(1, 1);

        assertTrue(result);
    }

    @Test
    void testIsBuyer() {
        when(userRoleRepo.existsByUserIdAndRoleId(1, 1)).thenReturn(true);

        boolean result = userRoleService.isBuyer(1);

        assertTrue(result);
    }
}

