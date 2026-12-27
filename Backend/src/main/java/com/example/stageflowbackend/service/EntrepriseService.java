package com.example.stageflowbackend.service;

import com.example.stageflowbackend.Entités.Entreprise;
import com.example.stageflowbackend.Entités.Etudiant;
import com.example.stageflowbackend.Entités.OffreStage;
import com.example.stageflowbackend.enums.Role;
import com.example.stageflowbackend.enums.StatutVerification;
import com.example.stageflowbackend.repository.CandidatureRepository;
import com.example.stageflowbackend.repository.EntrepriseRepository;
import com.example.stageflowbackend.repository.EtudiantRepository;
import com.example.stageflowbackend.repository.OffreStageRepository;
import com.example.stageflowbackend.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final OffreStageRepository offreStageRepository;
    private final EtudiantRepository etudiantRepository;
    private final CandidatureRepository candidatureRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public EntrepriseService(EntrepriseRepository entrepriseRepository,
                             OffreStageRepository offreStageRepository,
                             EtudiantRepository etudiantRepository,
                             CandidatureRepository candidatureRepository,
                             UtilisateurRepository utilisateurRepository,
                             PasswordEncoder passwordEncoder) {
        this.entrepriseRepository = entrepriseRepository;
        this.offreStageRepository = offreStageRepository;
        this.etudiantRepository = etudiantRepository;
        this.candidatureRepository = candidatureRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private static String normaliser(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public List<Entreprise> getAllEntreprises() {
        return entrepriseRepository.findAll();
    }

    public Optional<Entreprise> getEntrepriseById(Long id) {
        return entrepriseRepository.findById(id);
    }

    // L'email doit être unique parmi TOUS les utilisateurs (étudiants, entreprises, admins)
    public boolean emailExiste(String email) {
        String normalise = normaliser(email);
        return normalise != null && utilisateurRepository.findByEmail(normalise).isPresent();
    }

    public Entreprise creerEntreprise(Entreprise entreprise) {
        entreprise.setId(null);                                                // le client ne choisit pas l'id
        entreprise.setEmail(normaliser(entreprise.getEmail()));
        entreprise.setMotDePasse(passwordEncoder.encode(entreprise.getMotDePasse()));
        entreprise.setRole(Role.ENTREPRISE);
        entreprise.setStatut(StatutVerification.EN_ATTENTE);
        entreprise.setActif(true);
        return entrepriseRepository.save(entreprise);
    }

    public Optional<Entreprise> modifierEntreprise(Long id, Entreprise entrepriseModifiee) {
        return entrepriseRepository.findById(id)
                .map(entrepriseExistante -> {
                    entrepriseExistante.setNom(entrepriseModifiee.getNom());
                    entrepriseExistante.setPrenom(entrepriseModifiee.getPrenom());
                    entrepriseExistante.setNomEntreprise(entrepriseModifiee.getNomEntreprise());
                    entrepriseExistante.setDescription(entrepriseModifiee.getDescription());
                    entrepriseExistante.setSecteur(entrepriseModifiee.getSecteur());
                    entrepriseExistante.setLocalisation(entrepriseModifiee.getLocalisation());
                    entrepriseExistante.setSiteWeb(entrepriseModifiee.getSiteWeb());
                    return entrepriseRepository.save(entrepriseExistante);
                });
    }

    public boolean existeEntreprise(Long id) {
        return entrepriseRepository.existsById(id);
    }

    public boolean aDesOffres(Long id) {
        return offreStageRepository.existsByEntrepriseId(id);
    }

    public void supprimerEntreprise(Long id) {
        entrepriseRepository.deleteById(id);
    }

    // Toutes les offres de l'entreprise, tous statuts confondus
    public List<OffreStage> getOffresEntreprise(Long entrepriseId) {
        return offreStageRepository.findByEntrepriseId(entrepriseId);
    }

    // ----- Accès de l'entreprise aux candidats -----

    public List<Etudiant> getCandidats(Long entrepriseId) {
        return candidatureRepository.findEtudiantsByEntrepriseId(entrepriseId);
    }

    public boolean estCandidat(Long entrepriseId, Long etudiantId) {
        return candidatureRepository.existsByEtudiantIdAndOffreEntrepriseId(etudiantId, entrepriseId);
    }

    public Optional<Etudiant> getEtudiant(Long etudiantId) {
        return etudiantRepository.findById(etudiantId);
    }
}