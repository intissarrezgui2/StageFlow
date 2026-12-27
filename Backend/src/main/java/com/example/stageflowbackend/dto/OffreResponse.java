package com.example.stageflowbackend.dto;

import com.example.stageflowbackend.Entités.Competence;
import com.example.stageflowbackend.Entités.Entreprise;
import com.example.stageflowbackend.Entités.OffreStage;
import com.example.stageflowbackend.enums.StatutOffre;
import com.example.stageflowbackend.enums.TypeStage;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

// Offre telle que renvoyée par l'API : l'entreprise est un résumé public
// (pas d'email, de nom de contact, de rôle ni d'état de compte)
public record OffreResponse(
        Long id,
        String titre,
        String description,
        String domaine,
        TypeStage typeStage,
        Integer duree,
        String localisation,
        LocalDate dateLimite,
        StatutOffre statut,
        EntrepriseResume entreprise,
        List<Competence> competencesRequises) {

    public record EntrepriseResume(
            Long id,
            String nomEntreprise,
            String description,
            String secteur,
            String localisation,
            String siteWeb) {

        public static EntrepriseResume de(Entreprise e) {
            return new EntrepriseResume(
                    e.getId(),
                    e.getNomEntreprise(),
                    e.getDescription(),
                    e.getSecteur(),
                    e.getLocalisation(),
                    e.getSiteWeb());
        }
    }

    public static OffreResponse de(OffreStage o) {
        return new OffreResponse(
                o.getId(),
                o.getTitre(),
                o.getDescription(),
                o.getDomaine(),
                o.getTypeStage(),
                o.getDuree(),
                o.getLocalisation(),
                o.getDateLimite(),
                o.getStatut(),
                EntrepriseResume.de(o.getEntreprise()),
                o.getCompetencesRequises().stream()
                        .sorted(Comparator.comparing(Competence::getId))
                        .toList());
    }
}