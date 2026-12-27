package com.example.stageflowbackend.service;

import com.example.stageflowbackend.Entités.OffreStage;
import com.example.stageflowbackend.Entités.Signalement;
import com.example.stageflowbackend.Entités.Utilisateur;
import com.example.stageflowbackend.enums.StatutOffre;
import com.example.stageflowbackend.enums.StatutSignalement;
import com.example.stageflowbackend.repository.OffreStageRepository;
import com.example.stageflowbackend.repository.SignalementRepository;
import com.example.stageflowbackend.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SignalementService {

    private final SignalementRepository signalementRepository;
    private final OffreStageRepository offreStageRepository;
    private final UtilisateurRepository utilisateurRepository;

    public SignalementService(SignalementRepository signalementRepository,
                              OffreStageRepository offreStageRepository,
                              UtilisateurRepository utilisateurRepository) {
        this.signalementRepository = signalementRepository;
        this.offreStageRepository = offreStageRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Seule une offre PUBLIEE peut être signalée
    public Optional<OffreStage> offrePubliee(Long offreId) {
        return offreStageRepository.findById(offreId)
                .filter(o -> o.getStatut() == StatutOffre.PUBLIEE);
    }

    public boolean dejaSignale(Long auteurId, Long offreId) {
        return signalementRepository.existsByAuteurIdAndOffreIdAndStatut(
                auteurId, offreId, StatutSignalement.EN_ATTENTE);
    }

    @Transactional
    public Signalement creer(Long auteurId, OffreStage offre, String motif) {
        Utilisateur auteur = utilisateurRepository.findById(auteurId)
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable"));
        Signalement signalement = new Signalement();
        signalement.setAuteur(auteur);
        signalement.setOffre(offre);
        signalement.setMotif(motif);
        return signalementRepository.save(signalement);
    }

    public List<Signalement> lister(StatutSignalement statut) {
        return statut == null ? signalementRepository.findAll() : signalementRepository.findByStatut(statut);
    }

    public Optional<Signalement> trouver(Long id) {
        return signalementRepository.findById(id);
    }

    public boolean estEnAttente(Signalement signalement) {
        return signalement.getStatut() == StatutSignalement.EN_ATTENTE;
    }

    // Traiter : le signalement est TRAITE ; si demandé, l'offre publiée est retirée (REFUSEE)
    @Transactional
    public Signalement traiter(Signalement signalement, boolean retirerOffre) {
        signalement.traiter();
        OffreStage offre = signalement.getOffre();
        if (retirerOffre && offre.getStatut() == StatutOffre.PUBLIEE) {
            offre.setStatut(StatutOffre.REFUSEE);
            offreStageRepository.save(offre);
        }
        return signalementRepository.save(signalement);
    }

    @Transactional
    public Signalement rejeter(Signalement signalement) {
        signalement.rejeter();
        return signalementRepository.save(signalement);
    }
}