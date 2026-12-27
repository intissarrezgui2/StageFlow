package com.example.stageflowbackend.controller;

import com.example.stageflowbackend.Entités.Competence;
import com.example.stageflowbackend.exception.ErreurApiException;
import com.example.stageflowbackend.service.CompetenceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/competences")
public class CompetenceController {

    private final CompetenceService competenceService;

    public CompetenceController(CompetenceService competenceService) {
        this.competenceService = competenceService;
    }

    // Récupérer toutes les compétences
    @GetMapping
    public List<Competence> getAllCompetences() {
        return competenceService.getAllCompetences();
    }

    // Récupérer une compétence par son ID
    @GetMapping("/{id}")
    public ResponseEntity<Competence> getCompetenceById(@PathVariable Long id) {
        return competenceService.getCompetenceById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> ErreurApiException.introuvable("Compétence introuvable"));
    }

    // Créer une compétence (ADMIN)
    @PostMapping
    public ResponseEntity<Competence> creerCompetence(@Valid @RequestBody Competence competence) {
        if (competenceService.nomExiste(competence.getNom())) {
            throw ErreurApiException.conflit("Cette compétence existe déjà");                            // 409
        }
        return ResponseEntity.ok(competenceService.creerCompetence(competence));                         // 200
    }
}