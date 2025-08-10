package com.alten.demo.security;

import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class SecurityControler {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtEncoder jwtEncoder;

    private static final Logger log = LoggerFactory.getLogger(SecurityControler.class);


    @GetMapping("/profile")
    public Authentication  authentication(Authentication  authentication){
        return authentication;
    }

    @PostMapping("/token")
    public Map<String, String> login(@RequestBody LoginRequest request) {
        log.info("Tentative de connexion pour l'email : {}", request.getEmail());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Instant now = Instant.now();
        String scope = authentication.getAuthorities().stream()
                .map(a->a.getAuthority())
                .collect(Collectors.joining(" "));

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuedAt(now)
                .expiresAt(now.plus(10, ChronoUnit.MINUTES))
                .subject(request.getEmail())
                .claim("scope", scope)
                .build();

        JwtEncoderParameters jwtParams = JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS512).build(),
                claims
        );
        String jwt = jwtEncoder.encode(jwtParams).getTokenValue();
        log.info("Connexion réussie pour l'email : {}", request.getEmail());
        return Map.of("access-token", jwt);
    }
    @Data
    static class LoginRequest {
        private String email;
        private String password;
    }


}
