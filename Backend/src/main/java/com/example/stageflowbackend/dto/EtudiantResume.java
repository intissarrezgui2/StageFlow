package com.example.stageflowbackend.dto;

import com.example.stageflowbackend.Entités.Competence;
import com.example.stageflowbackend.Entités.Etudiant;

import java.util.Comparator;
import java.util.List;

// Étudiant tel que vu par une entreprise (candidatures) : ce qu'il faut pour le contacter et juger le profil.
// Pas de role, d'état du compte ni de nom de fichier du CV (cvPath) : aUnCv dit seulement si un CV existe.
public record EtudiantResume(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        String formation,
        String etablissement,
        String niveau,
        String ville,
        List<Competence> competences,
        boolean aUnCv) {

    public static EtudiantResume de(Etudiant e) {
        return new EtudiantResume(
                e.getId(),
                e.getNom(),
                e.getPrenom(),
                e.getEmail(),
                e.getTelephone(),
                e.getFormation(),
                e.getEtablissement(),
                e.getNiveau(),
                e.getVille(),
                e.getCompetences().stream()
                        .sorted(Comparator.comparing(Competence::getId))
                        .toList(),
                e.getCvPath() != null && !e.getCvPath().isBlank());
    }
}
