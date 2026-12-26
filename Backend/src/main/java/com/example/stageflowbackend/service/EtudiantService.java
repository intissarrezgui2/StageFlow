package com.example.stageflowbackend.service;

import com.example.stageflowbackend.Entités.Competence;
import com.example.stageflowbackend.Entités.Etudiant;
import com.example.stageflowbackend.enums.Role;
import com.example.stageflowbackend.repository.CandidatureRepository;
import com.example.stageflowbackend.repository.CompetenceRepository;
import com.example.stageflowbackend.repository.EtudiantRepository;
import com.example.stageflowbackend.repository.UtilisateurRepository;
import org.springframework.core.io.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CandidatureRepository candidatureRepository;
    private final CompetenceRepository competenceRepository;
    private final CvStorageService cvStorageService;
    private final PasswordEncoder passwordEncoder;

    public EtudiantService(EtudiantRepository etudiantRepository,
                           UtilisateurRepository utilisateurRepository,
                           CandidatureRepository candidatureRepository,
                           CompetenceRepository competenceRepository,
                           CvStorageService cvStorageService,
                           PasswordEncoder passwordEncoder) {
        this.etudiantRepository = etudiantRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.candidatureRepository = candidatureRepository;
        this.competenceRepository = competenceRepository;
        this.cvStorageService = cvStorageService;
        this.passwordEncoder = passwordEncoder;
    }

    private static String normaliser(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public List<Etudiant> getAllEtudiants() {
        return etudiantRepository.findAll();
    }

    public Optional<Etudiant> getEtudiantById(Long id) {
        return etudiantRepository.findById(id);
    }

    // L'email doit être unique parmi TOUS les utilisateurs (étudiants, entreprises, admins)
    public boolean emailExiste(String email) {
        String normalise = normaliser(email);
        return normalise != null && utilisateurRepository.findByEmail(normalise).isPresent();
    }

    public Etudiant creerEtudiant(Etudiant etudiant) {
        etudiant.setId(null);                                                  // le client ne choisit pas l'id
        etudiant.setEmail(normaliser(etudiant.getEmail()));
        etudiant.setMotDePasse(passwordEncoder.encode(etudiant.getMotDePasse()));
        etudiant.setRole(Role.ETUDIANT);                                       // rôle imposé par le Service
        etudiant.setActif(true);
        etudiant.setCompetences(new HashSet<>());                              // les compétences se définissent après
        return etudiantRepository.save(etudiant);
    }

    // Le CV n'est jamais modifié ici : il a ses propres endpoints
    public Optional<Etudiant> modifierEtudiant(Long id, Etudiant etudiantModifie) {
        return etudiantRepository.findById(id)
                .map(etudiantExistant -> {
                    etudiantExistant.setNom(etudiantModifie.getNom());
                    etudiantExistant.setPrenom(etudiantModifie.getPrenom());
                    etudiantExistant.setFormation(etudiantModifie.getFormation());
                    etudiantExistant.setEtablissement(etudiantModifie.getEtablissement());
                    etudiantExistant.setNiveau(etudiantModifie.getNiveau());
                    etudiantExistant.setVille(etudiantModifie.getVille());
                    etudiantExistant.setTelephone(etudiantModifie.getTelephone());
                    return etudiantRepository.save(etudiantExistant);
                });
    }

    public boolean existeEtudiant(Long id) {
        return etudiantRepository.existsById(id);
    }

    public boolean aDesCandidatures(Long id) {
        return candidatureRepository.existsByEtudiantId(id);
    }

    // Supprime aussi le fichier CV de l'étudiant
    public void supprimerEtudiant(Long id) {
        String cv = etudiantRepository.findById(id).map(Etudiant::getCvPath).orElse(null);
        etudiantRepository.deleteById(id);
        cvStorageService.supprimer(cv);
    }

    // ----- Compétences -----

    public boolean competencesExistent(List<Long> competenceIds) {
        return competenceRepository.findAllById(competenceIds).size()
                == new HashSet<>(competenceIds).size();
    }

    @Transactional
    public Optional<Etudiant> definirCompetences(Long etudiantId, List<Long> competenceIds) {
        return etudiantRepository.findById(etudiantId)
                .map(etudiant -> {
                    Set<Competence> competences =
                            new HashSet<>(competenceRepository.findAllById(competenceIds));
                    etudiant.setCompetences(competences);
                    return etudiantRepository.save(etudiant);
                });
    }

    // ----- CV -----

    public boolean estUnPdf(MultipartFile fichier) {
        return cvStorageService.estUnPdf(fichier);
    }

    // Enregistre le nouveau CV puis supprime l'ancien fichier
    public Optional<Etudiant> ajouterCv(Long id, MultipartFile fichier) {
        return etudiantRepository.findById(id)
                .map(etudiant -> {
                    String ancien = etudiant.getCvPath();
                    etudiant.setCvPath(cvStorageService.stocker(id, fichier));
                    Etudiant sauvegarde = etudiantRepository.save(etudiant);
                    cvStorageService.supprimer(ancien);
                    return sauvegarde;
                });
    }

    public Optional<Resource> chargerCv(Long id) {
        return etudiantRepository.findById(id)
                .flatMap(etudiant -> cvStorageService.charger(etudiant.getCvPath()));
    }

    // Vrai si un CV a été supprimé, faux si l'étudiant n'existe pas ou n'a pas de CV
    public boolean supprimerCv(Long id) {
        Optional<Etudiant> etudiant = etudiantRepository.findById(id);
        if (etudiant.isEmpty() || etudiant.get().getCvPath() == null) {
            return false;
        }
        String ancien = etudiant.get().getCvPath();
        etudiant.get().setCvPath(null);
        etudiantRepository.save(etudiant.get());
        cvStorageService.supprimer(ancien);
        return true;
    }
}