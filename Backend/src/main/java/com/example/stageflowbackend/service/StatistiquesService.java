package com.example.stageflowbackend.service;

import com.example.stageflowbackend.dto.StatistiquesAdmin;
import com.example.stageflowbackend.enums.StatutCandidature;
import com.example.stageflowbackend.enums.StatutOffre;
import com.example.stageflowbackend.enums.StatutSignalement;
import com.example.stageflowbackend.enums.StatutVerification;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;

@Service
public class StatistiquesService {

    @PersistenceContext
    private EntityManager em;

    public StatistiquesAdmin calculer() {
        return new StatistiquesAdmin(
                compter("Etudiant"),
                compter("Entreprise"),
                compter("Entreprise", StatutVerification.EN_ATTENTE),
                compter("Entreprise", StatutVerification.VERIFIEE),
                compter("Entreprise", StatutVerification.REFUSEE),
                compter("OffreStage"),
                compter("OffreStage", StatutOffre.EN_ATTENTE),
                compter("OffreStage", StatutOffre.PUBLIEE),
                compter("OffreStage", StatutOffre.CLOTUREE),
                compter("OffreStage", StatutOffre.REFUSEE),
                compter("Candidature"),
                compter("Candidature", StatutCandidature.EN_ATTENTE),
                compter("Candidature", StatutCandidature.ACCEPTEE),
                compter("Signalement", StatutSignalement.EN_ATTENTE)
        );
    }

    // Les noms d'entités sont des constantes écrites ci-dessus (jamais une saisie utilisateur)
    private long compter(String entite) {
        return em.createQuery("SELECT COUNT(x) FROM " + entite + " x", Long.class).getSingleResult();
    }

    private long compter(String entite, Object statut) {
        return em.createQuery("SELECT COUNT(x) FROM " + entite + " x WHERE x.statut = :s", Long.class)
                .setParameter("s", statut)
                .getSingleResult();
    }
}