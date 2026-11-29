package com.example.bloodbank.service;

import com.example.bloodbank.dto.request.ClientRequest;
import com.example.bloodbank.dto.request.PasswordUpdateRequest;
import com.example.bloodbank.entity.ClientEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ClientsServiceTest {

    private ClientRepository clientRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private ClientsService clientsService;

    @BeforeEach
    void setUp() {
        clientRepository = mock(ClientRepository.class);
        passwordEncoder = mock(BCryptPasswordEncoder.class);
        clientsService = new ClientsService(clientRepository, passwordEncoder);
    }

    @Test
    void findByIdReturnsClientWhenFound() {
        ClientEntity client = new ClientEntity();
        when(clientRepository.findById(7L)).thenReturn(Optional.of(client));

        assertSame(client, clientsService.findById(7L));
    }

    @Test
    void findByIdThrowsWhenClientDoesNotExist() {
        when(clientRepository.findById(7L)).thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> clientsService.findById(7L)
        );

        assertEquals("Client with id 7 not found", exception.getMessage());
    }

    @Test
    void createEncodesPasswordAndSavesClient() {
        ClientRequest request = new ClientRequest();
        request.setName("Ava");
        request.setEmail("ava@example.com");
        request.setPassword("password123");
        request.setCityId(3L);
        request.setBirthDate(LocalDate.of(2000, 1, 1));
        request.setBloodType("A+");
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(clientRepository.save(any(ClientEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        clientsService.create(request);

        var savedClient = org.mockito.ArgumentCaptor.forClass(ClientEntity.class);
        verify(clientRepository).save(savedClient.capture());
        assertEquals("Ava", savedClient.getValue().getName());
        assertEquals("encoded-password", savedClient.getValue().getPassword());
        assertNotNull(savedClient.getValue().getCreatedAt());
    }

    @Test
    void updatePasswordEncodesAndSavesNewPassword() {
        ClientEntity client = new ClientEntity();
        PasswordUpdateRequest request = new PasswordUpdateRequest();
        request.setPassword("123456789");
        request.setConfirmedPassword("123456789");
        when(passwordEncoder.encode("123456789")).thenReturn("encoded-password");

        clientsService.updatePassword(client, request);

        assertEquals("encoded-password", client.getPassword());
        assertNotNull(client.getUpdatedAt());
        verify(clientRepository).save(client);
    }
}
