package com.example.stageflowbackend.controller;

import com.example.stageflowbackend.Entités.Entreprise;
import com.example.stageflowbackend.Entités.Etudiant;
import com.example.stageflowbackend.dto.EtudiantResume;
import com.example.stageflowbackend.dto.OffreResponse;
import com.example.stageflowbackend.enums.Role;
import com.example.stageflowbackend.exception.ActionInterditeException;
import com.example.stageflowbackend.exception.ErreurApiException;
import com.example.stageflowbackend.security.Autorisations;
import com.example.stageflowbackend.service.EntrepriseService;
import com.example.stageflowbackend.service.EtudiantService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseController {

    private final EntrepriseService entrepriseService;
    private final EtudiantService etudiantService;

    public EntrepriseController(EntrepriseService entrepriseService,
                                EtudiantService etudiantService) {
        this.entrepriseService = entrepriseService;
        this.etudiantService = etudiantService;
    }

    // Récupérer toutes les entreprises (ADMIN)
    @GetMapping
    public List<Entreprise> getAllEntreprises() {
        return entrepriseService.getAllEntreprises();
    }

    // Récupérer une entreprise par son ID (utilisateur connecté).
    // Propriétaire et ADMIN : profil complet. Tout autre utilisateur connecté : résumé public
    // (id, nomEntreprise, description, secteur, localisation, siteWeb), sans email ni état du compte.
    @GetMapping("/{id}")
    public ResponseEntity<?> getEntrepriseById(@PathVariable Long id) {
        Entreprise entreprise = entrepriseService.getEntrepriseById(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Entreprise introuvable"));    // 404
        if (voitLeProfilComplet(id)) {
            return ResponseEntity.ok(entreprise);
        }
        return ResponseEntity.ok(OffreResponse.EntrepriseResume.de(entreprise));
    }

    private static boolean voitLeProfilComplet(Long idEntreprise) {
        Authentication a = Autorisations.authentificationCourante();
        return Autorisations.estAdmin(a)
                || (Autorisations.aLeRole(a, Role.ENTREPRISE)
                && idEntreprise.equals(Autorisations.idUtilisateur(a)));
    }

    // Créer une entreprise (inscription publique)
    @PostMapping
    public ResponseEntity<Entreprise> creerEntreprise(@Valid @RequestBody Entreprise entreprise) {
        if (entreprise.getEmail() == null || entreprise.getEmail().isBlank()
                || entreprise.getMotDePasse() == null || entreprise.getMotDePasse().isBlank()) {
            throw ErreurApiException.requeteInvalide("L'email et le mot de passe sont obligatoires");   // 400
        }
        if (entrepriseService.emailExiste(entreprise.getEmail())) {
            throw ErreurApiException.conflit("Cet email est déjà utilisé");                              // 409
        }
        return ResponseEntity.ok(entrepriseService.creerEntreprise(entreprise));                         // 200
    }

    // Modifier le profil d'une entreprise
    @PutMapping("/{id}")
    public ResponseEntity<Entreprise> modifierEntreprise(@PathVariable Long id,
                                                         @Valid @RequestBody Entreprise entrepriseModifiee) {
        return entrepriseService.modifierEntreprise(id, entrepriseModifiee)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> ErreurApiException.introuvable("Entreprise introuvable"));
    }

    // Supprimer une entreprise
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerEntreprise(@PathVariable Long id) {
        if (!entrepriseService.existeEntreprise(id)) {
            throw ErreurApiException.introuvable("Entreprise introuvable");                              // 404
        }
        if (entrepriseService.aDesOffres(id)) {
            throw ErreurApiException.conflit(
                    "Impossible de supprimer une entreprise qui a des offres");                          // 409
        }
        entrepriseService.supprimerEntreprise(id);
        return ResponseEntity.noContent().build();                                                       // 204
    }

    // ----- Offres de l'entreprise (tous statuts) -----

    @GetMapping("/{id}/offres")
    public ResponseEntity<List<OffreResponse>> getOffresEntreprise(@PathVariable Long id) {
        if (!entrepriseService.existeEntreprise(id)) {
            throw ErreurApiException.introuvable("Entreprise introuvable");                              // 404
        }
        return ResponseEntity.ok(entrepriseService.getOffresEntreprise(id).stream()
                .map(OffreResponse::de)
                .toList());
    }

    // ----- Accès aux candidats ({id} = entreprise propriétaire, vérifié par SecurityConfig) -----

    // Candidats ayant postulé aux offres de l'entreprise
    @GetMapping("/{id}/candidats")
    public ResponseEntity<List<EtudiantResume>> getCandidats(@PathVariable Long id) {
        if (!entrepriseService.existeEntreprise(id)) {
            throw ErreurApiException.introuvable("Entreprise introuvable");                              // 404
        }
        return ResponseEntity.ok(entrepriseService.getCandidats(id).stream()
                .map(EtudiantResume::de).toList());
    }

    // Profil d'un candidat
    @GetMapping("/{id}/candidats/{etudiantId}")
    public ResponseEntity<EtudiantResume> getCandidat(@PathVariable Long id,
                                                      @PathVariable Long etudiantId) {
        if (!entrepriseService.existeEntreprise(id)) {
            throw ErreurApiException.introuvable("Entreprise introuvable");                              // 404
        }
        Etudiant etudiant = entrepriseService.getEtudiant(etudiantId)
                .orElseThrow(() -> ErreurApiException.introuvable("Étudiant introuvable"));              // 404
        if (!entrepriseService.estCandidat(id, etudiantId)) {
            throw new ActionInterditeException("Cet étudiant n'a pas postulé à vos offres");             // 403
        }
        return ResponseEntity.ok(EtudiantResume.de(etudiant));
    }

    // CV d'un candidat
    @GetMapping("/{id}/candidats/{etudiantId}/cv")
    public ResponseEntity<Resource> getCvCandidat(@PathVariable Long id,
                                                  @PathVariable Long etudiantId) {
        if (!entrepriseService.existeEntreprise(id)) {
            throw ErreurApiException.introuvable("Entreprise introuvable");                              // 404
        }
        if (!etudiantService.existeEtudiant(etudiantId)) {
            throw ErreurApiException.introuvable("Étudiant introuvable");                                // 404
        }
        if (!entrepriseService.estCandidat(id, etudiantId)) {
            throw new ActionInterditeException("Cet étudiant n'a pas postulé à vos offres");             // 403
        }
        return etudiantService.chargerCv(etudiantId)
                .map(CvResponses::pdf)
                .orElseThrow(() -> ErreurApiException.introuvable("Cet étudiant n'a pas de CV"));        // 404
    }
}