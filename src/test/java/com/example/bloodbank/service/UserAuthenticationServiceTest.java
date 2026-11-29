package com.example.bloodbank.service;

import com.example.bloodbank.dto.request.AuthenticationRequest;
import com.example.bloodbank.entity.UserEntity;
import com.example.bloodbank.exception.AuthenticationException;
import com.example.bloodbank.repository.PersonalAccessTokenRepository;
import com.example.bloodbank.repository.UserRepository;
import com.example.bloodbank.util.JwtToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserAuthenticationServiceTest {

    private UserRepository userRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private PersonalAccessTokenRepository tokenRepository;
    private JwtToken jwtToken;
    private UserAuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(BCryptPasswordEncoder.class);
        tokenRepository = mock(PersonalAccessTokenRepository.class);
        jwtToken = mock(JwtToken.class);
        authenticationService = new UserAuthenticationService(
                userRepository,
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
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        assertThrows(AuthenticationException.class, () -> authenticationService.login(request));

        verifyNoInteractions(passwordEncoder, tokenRepository, jwtToken);
    }

    @Test
    void loginThrowsWhenPasswordDoesNotMatch() {
        AuthenticationRequest request = new AuthenticationRequest();
        request.setEmail("user@example.com");
        request.setPassword("123456789");
        UserEntity user = new UserEntity();
        user.setPassword("encoded-password");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456789", "encoded-password")).thenReturn(false);

        assertThrows(AuthenticationException.class, () -> authenticationService.login(request));

        verifyNoInteractions(tokenRepository, jwtToken);
    }

    @Test
    void logoutDeletesTokenAndClearsSecurityContext() {
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        "user", "credentials"
                )
        );

        authenticationService.logout("token-id");

        verify(tokenRepository).deleteById("token-id");
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
