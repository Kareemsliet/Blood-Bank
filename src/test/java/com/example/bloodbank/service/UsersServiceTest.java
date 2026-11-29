package com.example.bloodbank.service;

import com.example.bloodbank.dto.UserDto;
import com.example.bloodbank.dto.request.PasswordUpdateRequest;
import com.example.bloodbank.dto.request.UserRequest;
import com.example.bloodbank.dto.response.PaginationResponse;
import com.example.bloodbank.entity.RoleEntity;
import com.example.bloodbank.entity.UserEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.RoleRepository;
import com.example.bloodbank.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsersServiceTest {

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private UsersService usersService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        roleRepository = mock(RoleRepository.class);
        passwordEncoder = mock(BCryptPasswordEncoder.class);
        usersService = new UsersService(userRepository, roleRepository, passwordEncoder);
    }

    @Test
    void findByIdReturnsUserWhenFound() {
        UserEntity user = new UserEntity();

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));

        assertSame(user, usersService.findById(7L));
    }

    @Test
    void findByIdThrowsWhenUserDoesNotExist() {
        when(userRepository.findById(7L)).thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> usersService.findById(7L)
        );

        assertEquals("User with id 7 not found", exception.getMessage());
    }

    @Test
    void getPagination() {
        UserEntity user = new UserEntity();
        user.setId(7L);
        user.setName("Kareem");
        user.setEmail("kareem@example.com");

        when(userRepository.findByNameContaining(eq("Av"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user)));

        PaginationResponse result = usersService.getPagination(1, "Av");

        verify(userRepository).findByNameContaining(
                eq("Av"),
                eq(PageRequest.of(0, 12, Sort.by("createdAt").descending()))
        );

        assertTrue(result.isStatus());
        assertNotNull(result.getData());
    }

    @Test
    void getByIdMapsUserToDto() {
        UserEntity user = new UserEntity();
        user.setId(7L);
        user.setName("Kareem");
        user.setEmail("kareem@example.com");
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));

        UserDto result = usersService.getById(7L);

        assertEquals(7L, result.getId());
        assertEquals("Kareem", result.getName());
        assertEquals("kareem@example.com", result.getEmail());
    }

    @Test
    void createEncodesPasswordSetsCreatedAtAndSavesRoles() {
        UserRequest request = userRequest("password123");
        RoleEntity role = new RoleEntity();

        when(roleRepository.findAllById(List.of(3L))).thenReturn(List.of(role));

        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");

        when(userRepository.save(any(UserEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        usersService.create(request);

        var savedUser = org.mockito.ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(savedUser.capture());
        UserEntity user = savedUser.getValue();
        assertEquals("Kareem", user.getName());
        assertEquals("kareem@example.com", user.getEmail());
        assertEquals("encoded-password", user.getPassword());
        assertNotNull(user.getCreatedAt());
        assertTrue(user.getRoles().contains(role));

    }

    @Test
    void updateChangesProfileAndTimestampWithoutChangingPassword() {
        UserEntity user = new UserEntity();
        user.setPassword("existing-password");
        RoleEntity role = new RoleEntity();
        when(roleRepository.findAllById(List.of(3L))).thenReturn(List.of(role));

        usersService.update(user, userRequest(null));

        verify(userRepository).save(user);
        assertEquals("Kareem", user.getName());
        assertEquals("kareem@example.com", user.getEmail());
        assertEquals("existing-password", user.getPassword());
        assertNotNull(user.getUpdatedAt());
        assertTrue(user.getRoles().contains(role));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void updatePasswordEncodesNewPasswordAndSavesUser() {
        UserEntity user = new UserEntity();
        PasswordUpdateRequest request = new PasswordUpdateRequest();
        request.setPassword("12345678");
        request.setConfirmedPassword("123456789");
        when(passwordEncoder.encode("12345678")).thenReturn("encoded-password");

        usersService.updatePassword(user, request);

        assertEquals("encoded-password", user.getPassword());
        assertNotNull(user.getUpdatedAt());
        verify(userRepository).save(user);
    }

    @Test
    void deleteRemovesUser() {
        UserEntity user = new UserEntity();

        usersService.delete(user);

        verify(userRepository).delete(user);
    }

    private UserRequest userRequest(String password) {
        UserRequest request = new UserRequest();
        request.setName("Kareem");
        request.setEmail("kareem@example.com");
        request.setPassword(password);
        request.setRoleIds(List.of(3L));
        return request;
    }

}
