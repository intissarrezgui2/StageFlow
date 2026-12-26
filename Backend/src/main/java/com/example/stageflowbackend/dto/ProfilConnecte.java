package com.example.stageflowbackend.dto;
import com.example.stageflowbackend.Entités.Utilisateur;
import com.example.stageflowbackend.enums.Role;

public record ProfilConnecte(Long id, String email, Role role, String nom, String prenom) {

    public static ProfilConnecte de(Utilisateur u) {
        return new ProfilConnecte(u.getId(), u.getEmail(), u.getRole(), u.getNom(), u.getPrenom());
    }
}