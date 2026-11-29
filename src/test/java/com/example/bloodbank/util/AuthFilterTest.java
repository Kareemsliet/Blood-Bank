package com.example.bloodbank.util;

import com.example.bloodbank.dto.AuthPrincipalDto;
import com.example.bloodbank.entity.PersonalAccessTokenEntity;
import com.example.bloodbank.repository.PermissionRepository;
import com.example.bloodbank.repository.PersonalAccessTokenRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthFilterTest {

    private PermissionRepository permissionRepository;
    private PersonalAccessTokenRepository tokenRepository;
    private JwtToken jwtToken;
    private AuthFilter authFilter;

    @BeforeEach
    void setUp() {
        permissionRepository = mock(PermissionRepository.class);
        tokenRepository = mock(PersonalAccessTokenRepository.class);
        jwtToken = mock(JwtToken.class);
        authFilter = new AuthFilter(permissionRepository, tokenRepository, jwtToken);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void continuesWithoutAuthorizationHeader() throws Exception {
        FilterChain chain = mock(FilterChain.class);

        filter(new MockHttpServletRequest(), chain);

        verify(chain).doFilter(any(), any());
        verifyNoInteractions(jwtToken, tokenRepository, permissionRepository);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void continuesWhenAuthorizationHeaderIsNotBearer() throws Exception {
        MockHttpServletRequest request = request("/api/dashboard/users");
        request.addHeader("Authorization", "Basic credentials");
        FilterChain chain = mock(FilterChain.class);

        filter(request, chain);

        verify(chain).doFilter(any(), any());
        verifyNoInteractions(jwtToken, tokenRepository, permissionRepository);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void continuesWhenJwtIsInvalid() throws Exception {
        MockHttpServletRequest request = request("/api/me/profile");
        request.addHeader("Authorization", "Bearer invalid");
        when(jwtToken.getTokenPayload("invalid")).thenReturn(null);
        FilterChain chain = mock(FilterChain.class);

        filter(request, chain);

        verify(chain).doFilter(any(), any());
        verifyNoInteractions(tokenRepository, permissionRepository);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void authenticatesClientOnClientEndpointWithValidToken() throws Exception {
        MockHttpServletRequest request = authenticatedRequest("/api/me/profile", "clients");
        FilterChain chain = mock(FilterChain.class);
        PersonalAccessTokenEntity savedToken = token("clients", 42L);
        when(tokenRepository.findById("token-id")).thenReturn(Optional.of(savedToken));

        filter(request, chain);

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication);
        assertTrue(authentication.isAuthenticated());
        assertTrue(authentication.getAuthorities().isEmpty());
        assertInstanceOf(AuthPrincipalDto.class, authentication.getPrincipal());
        AuthPrincipalDto principal = (AuthPrincipalDto) authentication.getPrincipal();
        assertEquals("token-id", principal.getTokenId());
        assertEquals("clients", principal.getTokenableType());
        assertEquals(42L, principal.getTokenableId());
        verify(chain).doFilter(any(), any());
        verifyNoInteractions(permissionRepository);
    }

    @Test
    void authenticatesUserOnDashboardAndLoadsAuthorities() throws Exception {
        MockHttpServletRequest request = authenticatedRequest("/api/dashboard/users", "users");
        FilterChain chain = mock(FilterChain.class);
        PersonalAccessTokenEntity savedToken = token("users", 42L);
        when(tokenRepository.findById("token-id")).thenReturn(Optional.of(savedToken));
        when(permissionRepository.findAuthoritiesByUserId(42L))
                .thenReturn(Set.of("users.read", "users.write"));

        filter(request, chain);

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication);
        assertEquals(Set.of("users.read", "users.write"), authentication.getAuthorities()
                .stream().map(GrantedAuthority::getAuthority).collect(java.util.stream.Collectors.toSet()));
        verify(permissionRepository).findAuthoritiesByUserId(42L);
        verify(chain).doFilter(any(), any());
    }

    @Test
    void doesNotAuthenticateTokenForWrongEndpoint() throws Exception {
        MockHttpServletRequest request = authenticatedRequest("/api/dashboard/users", "clients");
        FilterChain chain = mock(FilterChain.class);
        when(tokenRepository.findById("token-id"))
                .thenReturn(Optional.of(token("clients", 42L)));

        filter(request, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(permissionRepository, never()).findAuthoritiesByUserId(anyLong());
        verify(chain).doFilter(any(), any());
    }

    @Test
    void doesNotAuthenticateExpiredToken() throws Exception {
        MockHttpServletRequest request = authenticatedRequest("/api/me/profile", "clients");
        FilterChain chain = mock(FilterChain.class);
        PersonalAccessTokenEntity expiredToken = token("clients", 42L);
        expiredToken.setExpiresAt(new Date(0));
        when(tokenRepository.findById("token-id")).thenReturn(Optional.of(expiredToken));

        filter(request, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(permissionRepository, never()).findAuthoritiesByUserId(anyLong());
        verify(chain).doFilter(any(), any());
    }

    @Test
    void doesNotAuthenticateWhenStoredTokenIdentityDoesNotMatchJwt() throws Exception {
        MockHttpServletRequest request = authenticatedRequest("/api/me/profile", "clients");
        FilterChain chain = mock(FilterChain.class);
        when(tokenRepository.findById("token-id"))
                .thenReturn(Optional.of(token("clients", 99L)));

        filter(request, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(permissionRepository, never()).findAuthoritiesByUserId(anyLong());
        verify(chain).doFilter(any(), any());
    }

    private void filter(MockHttpServletRequest request, FilterChain chain) throws Exception {
        authFilter.doFilterInternal(request, new MockHttpServletResponse(), chain);
    }

    private MockHttpServletRequest authenticatedRequest(String path, String tokenableType) {
        MockHttpServletRequest request = request(path);
        request.addHeader("Authorization", "Bearer valid");
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn("token-id");
        when(jwtToken.getTokenPayload("valid")).thenReturn(claims);
        when(jwtToken.getTokenableId(claims)).thenReturn(42L);
        when(jwtToken.getTokenableType(claims)).thenReturn(tokenableType);
        return request;
    }

    private MockHttpServletRequest request(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(path);
        return request;
    }

    private PersonalAccessTokenEntity token(String tokenableType, long tokenableId) {
        PersonalAccessTokenEntity token = new PersonalAccessTokenEntity();
        token.setId("token-id");
        token.setTokenableType(tokenableType);
        token.setTokenableId(tokenableId);
        token.setExpiresAt(new Date(System.currentTimeMillis() + 60_000));
        return token;
    }
}
