package com.alten.demo.security;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SecurityControlerTest {

    @InjectMocks
    private SecurityControler securityControler;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private Authentication authentication;


    @Mock
    private Jwt jwt;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLogin_shouldReturnAccessToken() {
        // Arrange
        SecurityControler.LoginRequest loginRequest = new SecurityControler.LoginRequest();
        loginRequest.setEmail("user@example.com");
        loginRequest.setPassword("password");

        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword());

        // Simuler l'authentification réussie
        when(authenticationManager.authenticate(any())).thenReturn(authentication);

        // Simuler les authorities retournées par l'authentification
        GrantedAuthority authority = () -> "USER";
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(authority);

        when(authentication.getAuthorities()).thenReturn((Collection)authorities);
        when(authentication.getName()).thenReturn(loginRequest.getEmail());

        // Simuler le JWT produit
        when(jwt.getTokenValue()).thenReturn("jwt-token-value");
        when(jwtEncoder.encode(any())).thenReturn(jwt);

        // Act
        Map<String, String> result = securityControler.login(loginRequest);

        // Assert
        assertThat(result).containsKey("access-token");
        assertThat(result.get("access-token")).isEqualTo("jwt-token-value");

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtEncoder).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void testAuthentication_shouldReturnAuthentication() {
        // Arrange
        Authentication auth = mock(Authentication.class);

        // Act
        Authentication result = securityControler.authentication(auth);

        // Assert
        assertThat(result).isSameAs(auth);
    }
}