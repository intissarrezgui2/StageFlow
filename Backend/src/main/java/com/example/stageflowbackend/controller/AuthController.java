package com.example.stageflowbackend.controller;

import com.example.stageflowbackend.Entités.Utilisateur;
import com.example.stageflowbackend.dto.AuthResponse;
import com.example.stageflowbackend.dto.LoginRequest;
import com.example.stageflowbackend.dto.ProfilConnecte;
import com.example.stageflowbackend.repository.UtilisateurRepository;
import com.example.stageflowbackend.security.Autorisations;
import com.example.stageflowbackend.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Faux hash BCrypt, calculé une seule fois : sert à "payer" le même temps de calcul
    // quand l'email n'existe pas (sinon on pourrait deviner les emails existants au chrono)
    private final String hashFactice;

    public AuthController(UtilisateurRepository utilisateurRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hashFactice = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    private static ResponseEntity<Map<String, Object>> erreur(HttpStatus statut, String message) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("status", statut.value());
        corps.put("message", message);
        return ResponseEntity.status(statut).body(corps);
    }

    // Connexion : même message ET même durée pour un email inconnu et un mauvais mot de passe
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Optional<Utilisateur> trouve = utilisateurRepository.findByEmail(email);

        // Le calcul BCrypt est TOUJOURS fait, même si l'email n'existe pas
        String hash = trouve.map(Utilisateur::getMotDePasse).orElse(hashFactice);
        boolean motDePasseCorrect = passwordEncoder.matches(request.motDePasse(), hash);

        if (trouve.isEmpty() || !motDePasseCorrect) {
            return erreur(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect");     // 401
        }
        Utilisateur utilisateur = trouve.get();
        if (!utilisateur.isActif()) {
            return erreur(HttpStatus.FORBIDDEN, "Compte désactivé");                       // 403
        }
        return ResponseEntity.ok(new AuthResponse(
                jwtService.generer(utilisateur),
                "Bearer",
                jwtService.dureeSecondes(),
                ProfilConnecte.de(utilisateur)));                                          // 200
    }

    // Profil de l'utilisateur du jeton
    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Long id = Autorisations.idUtilisateur(Autorisations.authentificationCourante());
        if (id == null) {
            return erreur(HttpStatus.UNAUTHORIZED, "Non authentifié");
        }
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(id);
        if (utilisateur.isEmpty()) {
            return erreur(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable");
        }
        return ResponseEntity.ok(ProfilConnecte.de(utilisateur.get()));
    }
}