package com.example.stageflowbackend.controller;

import com.example.stageflowbackend.Entités.Entreprise;
import com.example.stageflowbackend.Entités.Signalement;
import com.example.stageflowbackend.Entités.Utilisateur;
import com.example.stageflowbackend.dto.SignalementResponse;
import com.example.stageflowbackend.dto.StatistiquesAdmin;
import com.example.stageflowbackend.dto.UtilisateurAdminResponse;
import com.example.stageflowbackend.enums.Role;
import com.example.stageflowbackend.enums.StatutSignalement;
import com.example.stageflowbackend.enums.StatutVerification;
import com.example.stageflowbackend.exception.ActionInterditeException;
import com.example.stageflowbackend.exception.ErreurApiException;
import com.example.stageflowbackend.service.AdministrationService;
import com.example.stageflowbackend.service.SignalementService;
import com.example.stageflowbackend.service.StatistiquesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Toutes ces routes sont réservées au rôle ADMIN (règle /api/admin/** dans SecurityConfig)
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdministrationService administrationService;
    private final SignalementService signalementService;
    private final StatistiquesService statistiquesService;

    public AdminController(AdministrationService administrationService,
                           SignalementService signalementService,
                           StatistiquesService statistiquesService) {
        this.administrationService = administrationService;
        this.signalementService = signalementService;
        this.statistiquesService = statistiquesService;
    }

    // ----- Statistiques -----

    @GetMapping("/statistiques")
    public StatistiquesAdmin statistiques() {
        return statistiquesService.calculer();
    }

    // ----- Entreprises : vérification -----

    @GetMapping("/entreprises")
    public List<UtilisateurAdminResponse> entreprises(@RequestParam(required = false) StatutVerification statut) {
        return administrationService.listerEntreprises(statut);
    }

    @PatchMapping("/entreprises/{id}/verifier")
    public ResponseEntity<UtilisateurAdminResponse> verifierEntreprise(@PathVariable Long id) {
        return changerStatutEntreprise(id, StatutVerification.VERIFIEE);
    }

    @PatchMapping("/entreprises/{id}/refuser")
    public ResponseEntity<UtilisateurAdminResponse> refuserEntreprise(@PathVariable Long id) {
        return changerStatutEntreprise(id, StatutVerification.REFUSEE);
    }

    private ResponseEntity<UtilisateurAdminResponse> changerStatutEntreprise(Long id, StatutVerification nouveau) {
        Entreprise entreprise = administrationService.trouverEntreprise(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Entreprise introuvable"));            // 404
        if (entreprise.getStatut() == nouveau) {
            throw ErreurApiException.conflit("Cette entreprise a déjà ce statut");                       // 409
        }
        return ResponseEntity.ok(UtilisateurAdminResponse.de(
                administrationService.changerStatut(entreprise, nouveau)));
    }

    // ----- Utilisateurs : liste, activation -----

    @GetMapping("/utilisateurs")
    public List<UtilisateurAdminResponse> utilisateurs(@RequestParam(required = false) Role role) {
        return administrationService.listerUtilisateurs(role);
    }

    @PatchMapping("/utilisateurs/{id}/desactiver")
    public ResponseEntity<UtilisateurAdminResponse> desactiver(@PathVariable Long id) {
        return changerActivation(id, false);
    }

    @PatchMapping("/utilisateurs/{id}/activer")
    public ResponseEntity<UtilisateurAdminResponse> activer(@PathVariable Long id) {
        return changerActivation(id, true);
    }

    private ResponseEntity<UtilisateurAdminResponse> changerActivation(Long id, boolean actif) {
        Utilisateur utilisateur = administrationService.trouverUtilisateur(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Utilisateur introuvable"));           // 404
        if (utilisateur.getRole() == Role.ADMIN) {
            throw new ActionInterditeException(
                    "Le compte d'un administrateur ne peut pas être modifié");                           // 403
        }
        if (utilisateur.isActif() == actif) {
            throw ErreurApiException.conflit(
                    actif ? "Ce compte est déjà actif" : "Ce compte est déjà désactivé");                // 409
        }
        return ResponseEntity.ok(UtilisateurAdminResponse.de(
                administrationService.changerActivation(utilisateur, actif)));
    }

    // ----- Signalements -----

    @GetMapping("/signalements")
    public List<SignalementResponse> signalements(@RequestParam(required = false) StatutSignalement statut) {
        return signalementService.lister(statut).stream().map(SignalementResponse::de).toList();
    }

    // ?retirerOffre=true : l'offre signalée (si publiée) passe en REFUSEE et disparaît de la liste publique
    @PatchMapping("/signalements/{id}/traiter")
    public ResponseEntity<SignalementResponse> traiter(@PathVariable Long id,
                                                       @RequestParam(defaultValue = "false") boolean retirerOffre) {
        Signalement signalement = signalementService.trouver(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Signalement introuvable"));           // 404
        if (!signalementService.estEnAttente(signalement)) {
            throw ErreurApiException.conflit("Ce signalement est déjà clôturé");                         // 409
        }
        return ResponseEntity.ok(SignalementResponse.de(
                signalementService.traiter(signalement, retirerOffre)));
    }

    @PatchMapping("/signalements/{id}/rejeter")
    public ResponseEntity<SignalementResponse> rejeter(@PathVariable Long id) {
        Signalement signalement = signalementService.trouver(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Signalement introuvable"));
        if (!signalementService.estEnAttente(signalement)) {
            throw ErreurApiException.conflit("Ce signalement est déjà clôturé");
        }
        return ResponseEntity.ok(SignalementResponse.de(signalementService.rejeter(signalement)));
    }
}