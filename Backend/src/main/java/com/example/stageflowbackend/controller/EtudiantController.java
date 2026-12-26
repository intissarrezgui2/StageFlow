package com.example.stageflowbackend.controller;

import com.example.stageflowbackend.Entités.Etudiant;
import com.example.stageflowbackend.dto.CompetenceIdsRequest;
import com.example.stageflowbackend.exception.ErreurApiException;
import com.example.stageflowbackend.service.EtudiantService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private static final long TAILLE_MAX_CV = 5L * 1024 * 1024;   // 5 Mo

    private final EtudiantService etudiantService;

    public EtudiantController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    private static Map<String, Object> erreur(int status, String message) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("status", status);
        corps.put("message", message);
        return corps;
    }

    // Récupérer tous les étudiants (ADMIN)
    @GetMapping
    public List<Etudiant> getAllEtudiants() {
        return etudiantService.getAllEtudiants();
    }

    // Récupérer un étudiant par son ID
    @GetMapping("/{id}")
    public ResponseEntity<Etudiant> getEtudiantById(@PathVariable Long id) {
        return etudiantService.getEtudiantById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> ErreurApiException.introuvable("Étudiant introuvable"));
    }

    // Créer un étudiant (inscription publique)
    @PostMapping
    public ResponseEntity<Etudiant> creerEtudiant(@Valid @RequestBody Etudiant etudiant) {
        if (etudiant.getEmail() == null || etudiant.getEmail().isBlank()
                || etudiant.getMotDePasse() == null || etudiant.getMotDePasse().isBlank()) {
            throw ErreurApiException.requeteInvalide("L'email et le mot de passe sont obligatoires");   // 400
        }
        if (etudiantService.emailExiste(etudiant.getEmail())) {
            throw ErreurApiException.conflit("Cet email est déjà utilisé");                              // 409
        }
        return ResponseEntity.ok(etudiantService.creerEtudiant(etudiant));                               // 200
    }

    // Modifier le profil d'un étudiant
    @PutMapping("/{id}")
    public ResponseEntity<Etudiant> modifierEtudiant(@PathVariable Long id,
                                                     @Valid @RequestBody Etudiant etudiantModifie) {
        return etudiantService.modifierEtudiant(id, etudiantModifie)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> ErreurApiException.introuvable("Étudiant introuvable"));
    }

    // Supprimer un étudiant
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerEtudiant(@PathVariable Long id) {
        if (!etudiantService.existeEtudiant(id)) {
            throw ErreurApiException.introuvable("Étudiant introuvable");                                // 404
        }
        if (etudiantService.aDesCandidatures(id)) {
            throw ErreurApiException.conflit(
                    "Impossible de supprimer un étudiant qui a des candidatures");                       // 409
        }
        etudiantService.supprimerEtudiant(id);
        return ResponseEntity.noContent().build();                                                       // 204
    }

    // Définir les compétences d'un étudiant (remplace la liste)
    @PutMapping("/{id}/competences")
    public ResponseEntity<Etudiant> definirCompetences(@PathVariable Long id,
                                                       @Valid @RequestBody CompetenceIdsRequest request) {
        if (request.getCompetenceIds().contains(null)) {
            throw ErreurApiException.requeteInvalide("La liste de compétences contient une valeur vide"); // 400
        }
        if (!etudiantService.existeEtudiant(id)) {
            throw ErreurApiException.introuvable("Étudiant introuvable");                                // 404
        }
        if (!etudiantService.competencesExistent(request.getCompetenceIds())) {
            throw ErreurApiException.introuvable("Une ou plusieurs compétences sont introuvables");      // 404
        }
        return etudiantService.definirCompetences(id, request.getCompetenceIds())
                .map(ResponseEntity::ok)
                .orElseThrow(() -> ErreurApiException.introuvable("Étudiant introuvable"));
    }

    // ----- CV -----

    // Ajouter ou remplacer le CV (multipart/form-data, champ "fichier")
    @PostMapping(value = "/{id}/cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> ajouterCv(@PathVariable Long id,
                                       @RequestParam("fichier") MultipartFile fichier) {
        if (!etudiantService.existeEtudiant(id)) {
            throw ErreurApiException.introuvable("Étudiant introuvable");                                // 404
        }
        if (fichier.isEmpty()) {
            return ResponseEntity.badRequest().body(erreur(400, "Le fichier est vide."));
        }
        if (fichier.getSize() > TAILLE_MAX_CV) {
            return ResponseEntity.status(413).body(erreur(413, "Le CV ne doit pas dépasser 5 Mo."));
        }
        if (!etudiantService.estUnPdf(fichier)) {
            return ResponseEntity.status(415).body(erreur(415, "Seuls les fichiers PDF sont acceptés."));
        }
        return ResponseEntity.ok(etudiantService.ajouterCv(id, fichier)
                .orElseThrow(() -> ErreurApiException.introuvable("Étudiant introuvable")));             // 200
    }

    // Télécharger / afficher le CV
    @GetMapping("/{id}/cv")
    public ResponseEntity<Resource> telechargerCv(@PathVariable Long id) {
        return etudiantService.chargerCv(id)
                .map(CvResponses::pdf)
                .orElseThrow(() -> ErreurApiException.introuvable("CV introuvable"));                    // 404 : étudiant ou CV absent
    }

    // Supprimer le CV
    @DeleteMapping("/{id}/cv")
    public ResponseEntity<Void> supprimerCv(@PathVariable Long id) {
        if (etudiantService.supprimerCv(id)) {
            return ResponseEntity.noContent().build();                                                   // 204
        }
        throw ErreurApiException.introuvable("CV introuvable");                                          // 404
    }
}