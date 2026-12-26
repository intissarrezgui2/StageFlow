package com.example.stageflowbackend.dto;

import com.example.stageflowbackend.Entités.Candidature;
import com.example.stageflowbackend.enums.StatutCandidature;

import java.time.LocalDate;

// Candidature telle que renvoyée par l'API : offre au même format que la liste publique
// (entreprise réduite) et étudiant réduit (voir EtudiantResume).
public record CandidatureResponse(
        Long id,
        LocalDate dateCandidature,
        StatutCandidature statut,
        EtudiantResume etudiant,
        OffreResponse offre) {

    public static CandidatureResponse de(Candidature c) {
        return new CandidatureResponse(
                c.getId(),
                c.getDateCandidature(),
                c.getStatut(),
                EtudiantResume.de(c.getEtudiant()),
                OffreResponse.de(c.getOffre()));
    }
}
