package com.example.stageflowbackend.service;

import com.example.stageflowbackend.Entités.Candidature;
import com.example.stageflowbackend.enums.StatutCandidature;
import com.example.stageflowbackend.enums.StatutOffre;
import com.example.stageflowbackend.repository.CandidatureRepository;
import com.example.stageflowbackend.repository.EtudiantRepository;
import com.example.stageflowbackend.repository.OffreStageRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CandidatureService {

    private final CandidatureRepository candidatureRepository;
    private final EtudiantRepository etudiantRepository;
    private final OffreStageRepository offreStageRepository;

    public CandidatureService(CandidatureRepository candidatureRepository,
                              EtudiantRepository etudiantRepository,
                              OffreStageRepository offreStageRepository) {
        this.candidatureRepository = candidatureRepository;
        this.etudiantRepository = etudiantRepository;
        this.offreStageRepository = offreStageRepository;
    }

    public List<Candidature> getAllCandidatures() {
        return candidatureRepository.findAll();
    }

    public Optional<Candidature> getCandidatureById(Long id) {
        return candidatureRepository.findById(id);
    }

    public List<Candidature> getCandidaturesByEtudiant(Long etudiantId) {
        return candidatureRepository.findByEtudiantId(etudiantId);
    }

    public List<Candidature> getCandidaturesByOffre(Long offreId) {
        return candidatureRepository.findByOffreId(offreId);
    }

    public boolean etudiantExiste(Long etudiantId) {
        return etudiantRepository.existsById(etudiantId);
    }

    public boolean offreExiste(Long offreId) {
        return offreStageRepository.existsById(offreId);
    }

    // L'offre doit être PUBLIEE, d'une entreprise active, et sa date limite ne doit pas être dépassée
    public boolean offreOuverte(Long offreId) {
        return offreStageRepository.findById(offreId)
                .map(offre -> offre.getStatut() == StatutOffre.PUBLIEE
                        && offre.getEntreprise().isActif()
                        && (offre.getDateLimite() == null
                        || !offre.getDateLimite().isBefore(LocalDate.now())))
                .orElse(false);
    }

    public boolean dejaPostule(Long etudiantId, Long offreId) {
        return candidatureRepository.existsByEtudiantIdAndOffreId(etudiantId, offreId);
    }

    public Candidature postuler(Long etudiantId, Long offreId) {
        Candidature candidature = new Candidature();
        candidature.setEtudiant(etudiantRepository.findById(etudiantId).orElseThrow());
        candidature.setOffre(offreStageRepository.findById(offreId).orElseThrow());
        return candidatureRepository.save(candidature);
    }

    // ----- Changements de statut -----

    public boolean estEnAttente(Candidature candidature) {
        return candidature.getStatut() == StatutCandidature.EN_ATTENTE;
    }

    public Candidature accepter(Candidature candidature) {
        candidature.accepter();
        return candidatureRepository.save(candidature);
    }

    public Candidature refuser(Candidature candidature) {
        candidature.refuser();
        return candidatureRepository.save(candidature);
    }

    public Candidature annuler(Candidature candidature) {
        candidature.annuler();
        return candidatureRepository.save(candidature);
    }
}