package com.aotr.security;

import com.aotr.config.JwtProperties;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JwtSigningTest {

    @Test
    void hs256TokenCanBeEncodedAndDecodedWithConfiguredSecret() {
        JwtProperties properties = new JwtProperties();
        properties.setSigningSecret("test-only-signing-secret-for-tests-32");
        properties.setIssuer("test-issuer");
        properties.setAudience("test-audience");
        SecurityConfiguration configuration = new SecurityConfiguration();
        JwtEncoder encoder = configuration.jwtEncoder(properties);
        JwtDecoder decoder = configuration.jwtDecoder(properties);
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.getIssuer())
                .subject("user-1")
                .audience(List.of(properties.getAudience()))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .build();

        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        Jwt decoded = decoder.decode(token);

        assertThat(decoded.getHeaders()).containsEntry("alg", "HS256");
        assertThat(decoded.getSubject()).isEqualTo("user-1");
        assertThat(decoded.getAudience()).containsExactly(properties.getAudience());
    }
}