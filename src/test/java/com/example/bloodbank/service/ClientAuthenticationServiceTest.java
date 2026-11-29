package com.example.bloodbank.service;

import com.example.bloodbank.dto.request.AuthenticationRequest;
import com.example.bloodbank.entity.ClientEntity;
import com.example.bloodbank.exception.AuthenticationException;
import com.example.bloodbank.repository.ClientRepository;
import com.example.bloodbank.repository.PersonalAccessTokenRepository;
import com.example.bloodbank.util.JwtToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientAuthenticationServiceTest {

    private ClientRepository clientRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private PersonalAccessTokenRepository tokenRepository;
    private JwtToken jwtToken;
    private ClientAuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        clientRepository = mock(ClientRepository.class);
        passwordEncoder = mock(BCryptPasswordEncoder.class);
        tokenRepository = mock(PersonalAccessTokenRepository.class);
        jwtToken = mock(JwtToken.class);
        authenticationService = new ClientAuthenticationService(
                clientRepository,
                passwordEncoder,
                tokenRepository,
                jwtToken
        );
    }

    @Test
    void loginThrowsWhenEmailDoesNotExist() {
        AuthenticationRequest request = new AuthenticationRequest();
        request.setEmail("missing@example.com");
        request.setPassword("password123");
        when(clientRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        assertThrows(AuthenticationException.class, () -> authenticationService.login(request));

        verifyNoInteractions(passwordEncoder, tokenRepository, jwtToken);
    }

    @Test
    void loginThrowsWhenPasswordDoesNotMatch() {
        AuthenticationRequest request = new AuthenticationRequest();
        request.setEmail("client@example.com");
        request.setPassword("123456789");
        ClientEntity client = new ClientEntity();
        client.setPassword("encoded-password");
        when(clientRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(client));
        when(passwordEncoder.matches("123456789", "encoded-password")).thenReturn(false);

        assertThrows(AuthenticationException.class, () -> authenticationService.login(request));

        verifyNoInteractions(tokenRepository, jwtToken);
    }

    @Test
    void logoutDeletesTokenAndClearsSecurityContext() {
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        "client", "credentials"
                )
        );

        authenticationService.logout("token-id");

        verify(tokenRepository).deleteById("token-id");
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
