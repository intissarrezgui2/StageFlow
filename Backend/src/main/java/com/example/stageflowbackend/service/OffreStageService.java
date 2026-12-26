package com.example.stageflowbackend.service;

import com.example.stageflowbackend.Entités.Competence;
import com.example.stageflowbackend.Entités.OffreStage;
import com.example.stageflowbackend.enums.StatutOffre;
import com.example.stageflowbackend.enums.StatutVerification;
import com.example.stageflowbackend.exception.ActionInterditeException;
import com.example.stageflowbackend.repository.CandidatureRepository;
import com.example.stageflowbackend.repository.CompetenceRepository;
import com.example.stageflowbackend.repository.EntrepriseRepository;
import com.example.stageflowbackend.repository.OffreStageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class OffreStageService {

    private final OffreStageRepository offreStageRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final CandidatureRepository candidatureRepository;
    private final CompetenceRepository competenceRepository;

    public OffreStageService(OffreStageRepository offreStageRepository,
                             EntrepriseRepository entrepriseRepository,
                             CandidatureRepository candidatureRepository,
                             CompetenceRepository competenceRepository) {
        this.offreStageRepository = offreStageRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.candidatureRepository = candidatureRepository;
        this.competenceRepository = competenceRepository;
    }

    // Toutes les offres, tous statuts (ADMIN), paginées et triées selon le Pageable
    public Page<OffreStage> getAllOffres(Pageable pageable) {
        return offreStageRepository.findAll(pageable);
    }

    public Optional<OffreStage> getOffreById(Long id) {
        return offreStageRepository.findById(id);
    }

    // Liste publique : offres PUBLIEE, non expirées, d'une entreprise active. Filtres optionnels.
    public Page<OffreStage> rechercher(String domaine, String localisation, Long competenceId,
                                       Pageable pageable) {
        return offreStageRepository.rechercher(
                StatutOffre.PUBLIEE, LocalDate.now(),
                nettoyer(domaine), nettoyer(localisation), competenceId, pageable);
    }

    // Un filtre vide ou fait d'espaces est traité comme un filtre absent
    private String nettoyer(String valeur) {
        return (valeur == null || valeur.isBlank()) ? null : valeur.trim();
    }

    // Vide si l'entreprise n'existe pas. Refusé (403 + message) si elle n'est pas VERIFIEE.
    public Optional<OffreStage> creerOffre(OffreStage offre) {
        return entrepriseRepository.findById(offre.getEntreprise().getId())
                .map(entreprise -> {
                    if (entreprise.getStatut() != StatutVerification.VERIFIEE) {
                        throw new ActionInterditeException(
                                "Votre entreprise n'a pas encore été vérifiée par un administrateur");
                    }
                    offre.setId(null);                              // le client ne choisit pas l'id
                    offre.setEntreprise(entreprise);                // entreprise complète, lue en base
                    offre.setStatut(StatutOffre.EN_ATTENTE);        // publication = décision de l'administrateur
                    offre.setCompetencesRequises(new HashSet<>());  // les compétences se définissent après
                    return offreStageRepository.save(offre);
                });
    }

    public Optional<OffreStage> modifierOffre(Long id, OffreStage offreModifiee) {
        return offreStageRepository.findById(id)
                .map(offreExistante -> {
                    offreExistante.setTitre(offreModifiee.getTitre());
                    offreExistante.setDescription(offreModifiee.getDescription());
                    offreExistante.setDomaine(offreModifiee.getDomaine());
                    offreExistante.setTypeStage(offreModifiee.getTypeStage());
                    offreExistante.setDuree(offreModifiee.getDuree());
                    offreExistante.setLocalisation(offreModifiee.getLocalisation());
                    offreExistante.setDateLimite(offreModifiee.getDateLimite());
                    return offreStageRepository.save(offreExistante);
                });
    }

    public boolean existeOffre(Long id) {
        return offreStageRepository.existsById(id);
    }

    public boolean aDesCandidatures(Long id) {
        return candidatureRepository.existsByOffreId(id);
    }

    public void supprimerOffre(Long id) {
        offreStageRepository.deleteById(id);
    }

    // Vrai si TOUTES les compétences de la liste existent en base
    public boolean competencesExistent(List<Long> competenceIds) {
        return competenceRepository.findAllById(competenceIds).size()
                == new HashSet<>(competenceIds).size();
    }

    // Remplace la liste des compétences requises de l'offre
    @Transactional
    public Optional<OffreStage> definirCompetences(Long offreId, List<Long> competenceIds) {
        return offreStageRepository.findById(offreId)
                .map(offre -> {
                    Set<Competence> competences =
                            new HashSet<>(competenceRepository.findAllById(competenceIds));
                    offre.setCompetencesRequises(competences);
                    return offreStageRepository.save(offre);
                });
    }

    // ----- Changements de statut -----

    public boolean estEnAttente(OffreStage offre) {
        return offre.getStatut() == StatutOffre.EN_ATTENTE;
    }

    public boolean estPubliee(OffreStage offre) {
        return offre.getStatut() == StatutOffre.PUBLIEE;
    }

    public OffreStage publier(OffreStage offre) {
        offre.setStatut(StatutOffre.PUBLIEE);
        return offreStageRepository.save(offre);
    }

    public OffreStage refuser(OffreStage offre) {
        offre.setStatut(StatutOffre.REFUSEE);
        return offreStageRepository.save(offre);
    }

    public OffreStage cloturer(OffreStage offre) {
        offre.cloturer();   // méthode déjà présente dans ton entité
        return offreStageRepository.save(offre);
    }
}