package com.example.stageflowbackend.service;

import com.example.stageflowbackend.Entités.Entreprise;
import com.example.stageflowbackend.Entités.Utilisateur;
import com.example.stageflowbackend.dto.UtilisateurAdminResponse;
import com.example.stageflowbackend.enums.Role;
import com.example.stageflowbackend.enums.StatutVerification;
import com.example.stageflowbackend.repository.EntrepriseRepository;
import com.example.stageflowbackend.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdministrationService {

    private final UtilisateurRepository utilisateurRepository;
    private final EntrepriseRepository entrepriseRepository;

    public AdministrationService(UtilisateurRepository utilisateurRepository,
                                 EntrepriseRepository entrepriseRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.entrepriseRepository = entrepriseRepository;
    }

    // ----- Utilisateurs -----

    public List<UtilisateurAdminResponse> listerUtilisateurs(Role role) {
        return utilisateurRepository.findAll().stream()
                .filter(u -> role == null || u.getRole() == role)
                .map(UtilisateurAdminResponse::de)
                .toList();
    }

    public Optional<Utilisateur> trouverUtilisateur(Long id) {
        return utilisateurRepository.findById(id);
    }

    public Utilisateur changerActivation(Utilisateur utilisateur, boolean actif) {
        utilisateur.setActif(actif);
        return utilisateurRepository.save(utilisateur);
    }

    // ----- Entreprises -----

    public List<UtilisateurAdminResponse> listerEntreprises(StatutVerification statut) {
        return entrepriseRepository.findAll().stream()
                .filter(e -> statut == null || e.getStatut() == statut)
                .map(UtilisateurAdminResponse::de)
                .toList();
    }

    public Optional<Entreprise> trouverEntreprise(Long id) {
        return entrepriseRepository.findById(id);
    }

    public Entreprise changerStatut(Entreprise entreprise, StatutVerification nouveauStatut) {
        entreprise.setStatut(nouveauStatut);
        return entrepriseRepository.save(entreprise);
    }
}