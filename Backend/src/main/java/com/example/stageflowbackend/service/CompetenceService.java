package com.example.stageflowbackend.service;

import com.example.stageflowbackend.Entités.Competence;
import com.example.stageflowbackend.repository.CompetenceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompetenceService {

    private final CompetenceRepository competenceRepository;

    public CompetenceService(CompetenceRepository competenceRepository) {
        this.competenceRepository = competenceRepository;
    }

    public List<Competence> getAllCompetences() {
        return competenceRepository.findAll();
    }

    public Optional<Competence> getCompetenceById(Long id) {
        return competenceRepository.findById(id);
    }

    public boolean nomExiste(String nom) {
        return competenceRepository.existsByNomIgnoreCase(nom.trim());
    }

    public Competence creerCompetence(Competence competence) {
        competence.setId(null);                          // le client ne choisit pas l'id
        competence.setNom(competence.getNom().trim());   // on enlève les espaces autour
        return competenceRepository.save(competence);
    }
}