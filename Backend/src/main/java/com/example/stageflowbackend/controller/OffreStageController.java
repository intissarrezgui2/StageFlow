package com.example.stageflowbackend.controller;

import com.example.stageflowbackend.Entités.OffreStage;
import com.example.stageflowbackend.dto.CompetenceIdsRequest;
import com.example.stageflowbackend.dto.OffreResponse;
import com.example.stageflowbackend.enums.Role;
import com.example.stageflowbackend.exception.ActionInterditeException;
import com.example.stageflowbackend.exception.ErreurApiException;
import com.example.stageflowbackend.security.Autorisations;
import com.example.stageflowbackend.service.OffreStageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offres")
public class OffreStageController {

    private final OffreStageService offreStageService;

    public OffreStageController(OffreStageService offreStageService) {
        this.offreStageService = offreStageService;
    }

    // Toutes les offres pour un ADMIN, sinon seulement les offres visibles publiquement.
    // Paramètres optionnels : page (dès 0), size (1 à 50), tri (id, titre, dateLimite, duree), ordre (asc, desc).
    // Sans page ni size : liste complète. Avec page/size : infos dans les en-têtes X-Total-Count, etc.
    @GetMapping
    public ResponseEntity<List<OffreResponse>> getAllOffres(@RequestParam(required = false) Integer page,
                                                            @RequestParam(required = false) Integer size,
                                                            @RequestParam(required = false) String tri,
                                                            @RequestParam(required = false) String ordre) {
        Pageable pageable = Pagination.construire(page, size, tri, ordre);
        Page<OffreStage> resultat;
        if (Autorisations.estAdmin(Autorisations.authentificationCourante())) {
            resultat = offreStageService.getAllOffres(pageable);
        } else {
            resultat = offreStageService.rechercher(null, null, null, pageable);
        }
        return Pagination.reponse(resultat.map(OffreResponse::de), pageable);
    }

    // Rechercher les offres publiées (filtres optionnels, mêmes paramètres de pagination/tri)
    @GetMapping("/recherche")
    public ResponseEntity<List<OffreResponse>> rechercher(@RequestParam(required = false) String domaine,
                                                          @RequestParam(required = false) String localisation,
                                                          @RequestParam(required = false) Long competenceId,
                                                          @RequestParam(required = false) Integer page,
                                                          @RequestParam(required = false) Integer size,
                                                          @RequestParam(required = false) String tri,
                                                          @RequestParam(required = false) String ordre) {
        Pageable pageable = Pagination.construire(page, size, tri, ordre);
        Page<OffreStage> resultat =
                offreStageService.rechercher(domaine, localisation, competenceId, pageable);
        return Pagination.reponse(resultat.map(OffreResponse::de), pageable);
    }

    // Une offre : publique si PUBLIEE, sinon visible par son entreprise ou un ADMIN (404 pour les autres)
    @GetMapping("/{id}")
    public ResponseEntity<OffreResponse> getOffreById(@PathVariable Long id) {
        OffreStage offre = offreStageService.getOffreById(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Offre introuvable"));       // 404
        if (offreStageService.estPubliee(offre) || peutVoir(offre)) {
            return ResponseEntity.ok(OffreResponse.de(offre));
        }
        throw ErreurApiException.introuvable("Offre introuvable");                              // 404
    }

    private boolean peutVoir(OffreStage offre) {
        Authentication a = Autorisations.authentificationCourante();
        if (Autorisations.estAdmin(a)) {
            return true;
        }
        Long uid = Autorisations.idUtilisateur(a);
        return Autorisations.aLeRole(a, Role.ENTREPRISE)
                && uid != null
                && offre.getEntreprise().getId().equals(uid);
    }

    // Créer une offre : l'entreprise du corps doit être celle du jeton
    @PostMapping
    public ResponseEntity<OffreResponse> creerOffre(@Valid @RequestBody OffreStage offre) {
        if (offre.getEntreprise() == null || offre.getEntreprise().getId() == null) {
            throw ErreurApiException.requeteInvalide("L'entreprise de l'offre est obligatoire");   // 400
        }
        Long idJeton = Autorisations.idUtilisateur(Autorisations.authentificationCourante());
        if (idJeton == null || !idJeton.equals(offre.getEntreprise().getId())) {
            throw new ActionInterditeException(
                    "Vous ne pouvez créer une offre que pour votre propre entreprise");            // 403
        }
        return offreStageService.creerOffre(offre)
                .map(creee -> ResponseEntity.ok(OffreResponse.de(creee)))                          // 200
                .orElseThrow(() -> ErreurApiException.introuvable("Entreprise introuvable"));      // 404
    }

    // Modifier une offre
    @PutMapping("/{id}")
    public ResponseEntity<OffreResponse> modifierOffre(@PathVariable Long id,
                                                       @Valid @RequestBody OffreStage offreModifiee) {
        return offreStageService.modifierOffre(id, offreModifiee)
                .map(modifiee -> ResponseEntity.ok(OffreResponse.de(modifiee)))
                .orElseThrow(() -> ErreurApiException.introuvable("Offre introuvable"));
    }

    // Supprimer une offre
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerOffre(@PathVariable Long id) {
        if (!offreStageService.existeOffre(id)) {
            throw ErreurApiException.introuvable("Offre introuvable");                             // 404
        }
        if (offreStageService.aDesCandidatures(id)) {
            throw ErreurApiException.conflit(
                    "Impossible de supprimer une offre qui a déjà des candidatures");              // 409
        }
        offreStageService.supprimerOffre(id);
        return ResponseEntity.noContent().build();                                                 // 204
    }

    // Définir les compétences requises d'une offre (remplace la liste)
    @PutMapping("/{id}/competences")
    public ResponseEntity<OffreResponse> definirCompetences(@PathVariable Long id,
                                                            @Valid @RequestBody CompetenceIdsRequest request) {
        if (request.getCompetenceIds().contains(null)) {
            throw ErreurApiException.requeteInvalide("La liste de compétences contient une valeur vide");  // 400
        }
        if (!offreStageService.existeOffre(id)) {
            throw ErreurApiException.introuvable("Offre introuvable");                             // 404
        }
        if (!offreStageService.competencesExistent(request.getCompetenceIds())) {
            throw ErreurApiException.introuvable("Une ou plusieurs compétences sont introuvables"); // 404
        }
        return offreStageService.definirCompetences(id, request.getCompetenceIds())
                .map(offre -> ResponseEntity.ok(OffreResponse.de(offre)))
                .orElseThrow(() -> ErreurApiException.introuvable("Offre introuvable"));
    }

    // Publier une offre (ADMIN seulement, vérifié par SecurityConfig)
    @PatchMapping("/{id}/publier")
    public ResponseEntity<OffreResponse> publier(@PathVariable Long id) {
        OffreStage offre = offreStageService.getOffreById(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Offre introuvable"));           // 404
        if (!offreStageService.estEnAttente(offre)) {
            throw ErreurApiException.conflit("Seule une offre en attente peut être publiée");      // 409
        }
        return ResponseEntity.ok(OffreResponse.de(offreStageService.publier(offre)));
    }

    // Refuser une offre (ADMIN seulement)
    @PatchMapping("/{id}/refuser")
    public ResponseEntity<OffreResponse> refuser(@PathVariable Long id) {
        OffreStage offre = offreStageService.getOffreById(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Offre introuvable"));
        if (!offreStageService.estEnAttente(offre)) {
            throw ErreurApiException.conflit("Seule une offre en attente peut être refusée");
        }
        return ResponseEntity.ok(OffreResponse.de(offreStageService.refuser(offre)));
    }

    // Clôturer une offre (l'entreprise propriétaire)
    @PatchMapping("/{id}/cloturer")
    public ResponseEntity<OffreResponse> cloturer(@PathVariable Long id) {
        OffreStage offre = offreStageService.getOffreById(id)
                .orElseThrow(() -> ErreurApiException.introuvable("Offre introuvable"));
        if (!offreStageService.estPubliee(offre)) {
            throw ErreurApiException.conflit("Seule une offre publiée peut être clôturée");
        }
        return ResponseEntity.ok(OffreResponse.de(offreStageService.cloturer(offre)));
    }
}