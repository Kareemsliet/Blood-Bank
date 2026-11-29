package com.example.bloodbank.service;

import com.example.bloodbank.entity.PermissionEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.PermissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PermissionsServiceTest {

    private PermissionRepository permissionRepository;
    private PermissionsService permissionsService;

    @BeforeEach
    void setUp() {
        permissionRepository = mock(PermissionRepository.class);
        permissionsService = new PermissionsService(permissionRepository);
    }

    @Test
    void findByIdReturnsPermissionWhenFound() {
        PermissionEntity permission = new PermissionEntity();
        when(permissionRepository.findById(7L)).thenReturn(Optional.of(permission));

        assertSame(permission, permissionsService.findById(7L));
    }

    @Test
    void findByIdThrowsWhenPermissionDoesNotExist() {
        when(permissionRepository.findById(7L)).thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> permissionsService.findById(7L)
        );

        assertEquals("Permission with id 7 not found", exception.getMessage());
    }
}
