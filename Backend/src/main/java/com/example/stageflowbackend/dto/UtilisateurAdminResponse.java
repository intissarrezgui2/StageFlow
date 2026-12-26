package com.example.stageflowbackend.dto;

import com.example.stageflowbackend.Entités.Entreprise;
import com.example.stageflowbackend.Entités.Utilisateur;
import com.example.stageflowbackend.enums.Role;
import com.example.stageflowbackend.enums.StatutVerification;

public record UtilisateurAdminResponse(
        Long id,
        String email,
        String nom,
        String prenom,
        Role role,
        boolean actif,
        StatutVerification statutVerification,   // null sauf pour une entreprise
        String nomEntreprise                     // null sauf pour une entreprise
) {
    public static UtilisateurAdminResponse de(Utilisateur u) {
        StatutVerification statut = null;
        String nomEntreprise = null;
        if (u instanceof Entreprise e) {
            statut = e.getStatut();
            nomEntreprise = e.getNomEntreprise();
        }
        return new UtilisateurAdminResponse(u.getId(), u.getEmail(), u.getNom(), u.getPrenom(),
                u.getRole(), u.isActif(), statut, nomEntreprise);
    }
}