package com.example.stageflowbackend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // static : évite une dépendance circulaire avec les services qui l'utilisent
    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter autorites = new JwtGrantedAuthoritiesConverter();
        autorites.setAuthoritiesClaimName("role");
        autorites.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertisseur = new JwtAuthenticationConverter();
        convertisseur.setJwtGrantedAuthoritiesConverter(autorites);
        return convertisseur;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           Autorisations aut,
                                           JwtAuthenticationConverter convertisseur,
                                           ReponsesSecurite reponses) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(reponses)
                        .accessDeniedHandler(reponses))
                .authorizeHttpRequests(a -> a
                        // ----- Public -----
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/etudiants", "/api/entreprises").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/competences", "/api/competences/{id}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/offres", "/api/offres/recherche", "/api/offres/{id}").permitAll()

                        // ----- Utilisateur connecté -----
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/entreprises/{id}").authenticated()

                        // ----- ADMIN seul -----
                        .requestMatchers(HttpMethod.GET, "/api/etudiants", "/api/entreprises", "/api/candidatures").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/competences").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/offres/{id}/publier", "/api/offres/{id}/refuser").hasRole("ADMIN")

                        // ----- Étudiant propriétaire (ou ADMIN) -----
                        .requestMatchers("/api/etudiants/{id}", "/api/etudiants/{id}/**").access(aut.etudiantProprietaire("id"))
                        .requestMatchers(HttpMethod.GET, "/api/candidatures/etudiant/{etudiantId}").access(aut.etudiantProprietaire("etudiantId"))
                        .requestMatchers(HttpMethod.POST, "/api/candidatures").hasRole("ETUDIANT")
                        .requestMatchers(HttpMethod.PATCH, "/api/candidatures/{id}/annuler").access(aut.etudiantDeLaCandidature("id"))

                        // ----- Entreprise propriétaire (ou ADMIN) -----
                        .requestMatchers("/api/entreprises/{id}", "/api/entreprises/{id}/**").access(aut.entrepriseProprietaire("id"))
                        .requestMatchers(HttpMethod.POST, "/api/offres").hasRole("ENTREPRISE")
                        .requestMatchers("/api/offres/{id}", "/api/offres/{id}/**").access(aut.proprietaireOffre("id"))
                        .requestMatchers(HttpMethod.GET, "/api/candidatures/offre/{offreId}").access(aut.proprietaireOffre("offreId"))
                        .requestMatchers(HttpMethod.PATCH, "/api/candidatures/{id}/accepter", "/api/candidatures/{id}/refuser").access(aut.entrepriseDeLaCandidature("id"))

                        // ----- Une candidature : étudiant auteur, entreprise de l'offre ou ADMIN -----
                        .requestMatchers(HttpMethod.GET, "/api/candidatures/{id}").access(aut.partieALaCandidature("id"))
                        // ADMIN : toute l'administration (étape 8)
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // ETUDIANT : signaler une offre (étape 8)
                        .requestMatchers(HttpMethod.POST, "/api/signalements").hasRole("ETUDIANT")
                        // ----- Tout le reste est interdit -----
                        .anyRequest().denyAll())
                .oauth2ResourceServer(o -> o
                        .authenticationEntryPoint(reponses)
                        .accessDeniedHandler(reponses)
                        .jwt(j -> j.jwtAuthenticationConverter(convertisseur)));
        return http.build();
    }
}