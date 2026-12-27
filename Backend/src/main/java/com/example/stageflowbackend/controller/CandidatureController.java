package com.example.stageflowbackend.controller;

import com.example.stageflowbackend.Entités.Candidature;
import com.example.stageflowbackend.dto.CandidatureRequest;
import com.example.stageflowbackend.dto.CandidatureResponse;
import com.example.stageflowbackend.exception.ActionInterditeException;
import com.example.stageflowbackend.exception.ErreurApiException;
import com.example.stageflowbackend.security.Autorisations;
import com.example.stageflowbackend.service.CandidatureService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidatures")
public class CandidatureController {

    private final CandidatureService candidatureService;

    public CandidatureController(CandidatureService candidatureService) {
        this.candidatureService = candidatureService;
    }

    // Récupérer toutes les candidatures (ADMIN)
    @GetMapping
    public List<CandidatureResponse> getAllCandidatures() {
        return candidatureService.getAllCandidatures().stream().map(CandidatureResponse::de).toList();
    }

    // Postuler à une offre : l'étudiant ne peut postuler que pour lui-même
    @PostMapping
    public ResponseEntity<CandidatureResponse> postuler(@Valid @RequestBody CandidatureRequest request) {
        Long idJeton = Autorisations.idUtilisateur(Autorisations.authentificationCourante());
        if (idJeton == null || !idJeton.equals(request.getEtudiantId())) {
            throw new ActionInterditeException("Vous ne pouvez postuler que pour votre propre compte");  // 403
        }
        if (!candidatureService.etudiantExiste(request.getEtudiantId())) {
            throw ErreurApiException.introuvable("Étudiant introuvable");                                // 404
        }
        if (!candidatureService.offreExiste(request.getOffreId())) {
            throw ErreurApiException.introuvable("Offre introuvable");                                   // 404
        }
        if (!candidatureService.offreOuverte(request.getOffreId())) {
            throw ErreurApiException.conflit("Cette offre n'accepte plus de candidatures");              // 409
        }
        if (candidatureService.dejaPostule(request.getEtudiantId(), request.getOffreId())) {
            throw ErreurApiException.conflit("Vous avez déjà postulé à cette offre");                    // 409
        }
        return ResponseEntity.ok(CandidatureResponse.de(
                candidatureService.postuler(request.getEtudiantId(), request.getOffreId())));
    }

    // Candidatures d'un étudiant
    @GetMapping("/etudiant/{etudiantId}")
    public ResponseEntity<List<CandidatureResponse>> getCandidaturesByEtudiant(@PathVariable Long etudiantId) {
        if (!candidatureService.etudiantExiste(etudiantId)) {
            throw ErreurApiException.introuvable("Étudiant introuvable");                                // 404
        }
        return ResponseEntity.ok(candidatureService.getCandidaturesByEtudiant(etudiantId).stream()
                .map(CandidatureResponse::de).toList());
    }

    // Candidatures reçues pour une offre
    @GetMapping("/offre/{offreId}")
    public ResponseEntity<List<CandidatureResponse>> getCandidaturesByOffre(@PathVariable Long offreId) {
        if (!candidatureService.offreExiste(offreId)) {
            throw ErreurApiException.introuvable("Offre introuvable");                                   // 404
        }
        return ResponseEntity.ok(candidatureService.getCandidaturesByOffre(offreId).stream()
                .map(CandidatureResponse::de).toList());
    }

    // Récupérer une candidature par son ID
    @GetMapping("/{id}")
    public ResponseEntity<CandidatureResponse> getCandidatureById(@PathVariable Long id) {
        return candidatureService.getCandidatureById(id)
                .map(c -> ResponseEntity.ok(CandidatureResponse.de(c)))
                .orElseThrow(() -> ErreurApiException.introuvable("Candidature introuvable"));
    }

    // Accepter une candidature
    @PatchMapping("/{id}/accepter")
    public ResponseEntity<CandidatureResponse> accepter(@PathVariable Long id) {
        Candidature candidature = candidatureService.getCandidatureById(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Candidature introuvable"));           // 404
        if (!candidatureService.estEnAttente(candidature)) {
            throw ErreurApiException.conflit("Seule une candidature en attente peut être acceptée");     // 409
        }
        return ResponseEntity.ok(CandidatureResponse.de(candidatureService.accepter(candidature)));
    }

    // Refuser une candidature
    @PatchMapping("/{id}/refuser")
    public ResponseEntity<CandidatureResponse> refuser(@PathVariable Long id) {
        Candidature candidature = candidatureService.getCandidatureById(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Candidature introuvable"));
        if (!candidatureService.estEnAttente(candidature)) {
            throw ErreurApiException.conflit("Seule une candidature en attente peut être refusée");
        }
        return ResponseEntity.ok(CandidatureResponse.de(candidatureService.refuser(candidature)));
    }

    // Annuler une candidature (autorisé même si l'offre est clôturée)
    @PatchMapping("/{id}/annuler")
    public ResponseEntity<CandidatureResponse> annuler(@PathVariable Long id) {
        Candidature candidature = candidatureService.getCandidatureById(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Candidature introuvable"));
        if (!candidatureService.estEnAttente(candidature)) {
            throw ErreurApiException.conflit("Seule une candidature en attente peut être annulée");
        }
        return ResponseEntity.ok(CandidatureResponse.de(candidatureService.annuler(candidature)));
    }
}