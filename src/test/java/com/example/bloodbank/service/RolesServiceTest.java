package com.example.bloodbank.service;

import com.example.bloodbank.dto.request.RoleRequest;
import com.example.bloodbank.entity.PermissionEntity;
import com.example.bloodbank.entity.RoleEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.PermissionRepository;
import com.example.bloodbank.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RolesServiceTest {

    private RoleRepository roleRepository;
    private PermissionRepository permissionRepository;
    private RolesService rolesService;

    @BeforeEach
    void setUp() {
        roleRepository = mock(RoleRepository.class);
        permissionRepository = mock(PermissionRepository.class);
        rolesService = new RolesService(roleRepository, permissionRepository);
    }

    @Test
    void findByIdReturnsRoleWhenFound() {
        RoleEntity role = new RoleEntity();
        when(roleRepository.findById(7L)).thenReturn(Optional.of(role));

        assertSame(role, rolesService.findById(7L));
    }

    @Test
    void findByIdThrowsWhenRoleDoesNotExist() {
        when(roleRepository.findById(7L)).thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> rolesService.findById(7L)
        );

        assertEquals("Role with id 7 not found", exception.getMessage());
    }

    @Test
    void createSavesRoleAndRequestedPermissions() {
        RoleRequest request = new RoleRequest();
        request.setName("Admin");
        request.setPermissionIds(List.of(2L));
        PermissionEntity permission = new PermissionEntity();
        when(permissionRepository.findAllById(List.of(2L))).thenReturn(List.of(permission));
        when(roleRepository.save(any(RoleEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        rolesService.create(request);

        var savedRole = org.mockito.ArgumentCaptor.forClass(RoleEntity.class);
        verify(roleRepository).save(savedRole.capture());
        assertEquals("Admin", savedRole.getValue().getName());
        assertNotNull(savedRole.getValue().getCreatedAt());
        assertTrue(savedRole.getValue().getPermissions().contains(permission));
    }
}
