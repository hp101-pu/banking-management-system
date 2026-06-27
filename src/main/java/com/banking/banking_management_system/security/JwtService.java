package com.banking.banking_management_system.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.stream.Collectors;

import static java.time.LocalTime.now;

@Service
//  creation of JWT tokens
public class JwtService {
    private final JwtEncoder jwtEncoder;
    public JwtService(JwtEncoder jwtEncoder){
        this.jwtEncoder= jwtEncoder;
    }
    public String generateToken(Authentication authentication){
        Instant now= Instant.now();
        String scope= authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(" "));
        JwtClaimsSet claims= JwtClaimsSet.builder()
                .issuer("banking-app")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60*60))
                .subject(authentication.getName())
                .claim("scope",scope)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(claims))
                        .getTokenValue();

    }

}
