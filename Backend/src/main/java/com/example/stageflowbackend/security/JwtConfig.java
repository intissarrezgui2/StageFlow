package com.example.stageflowbackend.security;

import com.example.stageflowbackend.Entités.Utilisateur;
import com.example.stageflowbackend.repository.UtilisateurRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtConfig {

    // Clé HS256 : au moins 32 octets (256 bits)
    private static SecretKey cle(String secret) {
        byte[] octets = secret.getBytes(StandardCharsets.UTF_8);
        if (octets.length < 32) {
            throw new IllegalStateException("app.jwt.secret doit contenir au moins 32 octets (256 bits)");
        }
        return new SecretKeySpec(octets, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(@Value("${app.jwt.secret}") String secret) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(cle(secret)));
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${app.jwt.secret}") String secret,
                                 UtilisateurRepository utilisateurs) {
        NimbusJwtDecoder decodeur = NimbusJwtDecoder.withSecretKey(cle(secret))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        // Après les contrôles habituels (signature, expiration) : le compte doit exister et être actif
        OAuth2TokenValidator<Jwt> compteActif = jwt -> {
            Object uid = jwt.getClaim("uid");
            boolean actif = uid instanceof Number n
                    && utilisateurs.findById(n.longValue()).map(Utilisateur::isActif).orElse(false);
            return actif
                    ? OAuth2TokenValidatorResult.success()
                    : OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Compte désactivé ou inexistant", null));
        };

        decodeur.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefault(), compteActif));
        return decodeur;
    }
}