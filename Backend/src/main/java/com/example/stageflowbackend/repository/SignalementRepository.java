package com.example.stageflowbackend.repository;

import com.example.stageflowbackend.Entités.Signalement;
import com.example.stageflowbackend.enums.StatutSignalement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SignalementRepository extends JpaRepository<Signalement, Long> {

    List<Signalement> findByStatut(StatutSignalement statut);

    boolean existsByAuteurIdAndOffreIdAndStatut(Long auteurId, Long offreId, StatutSignalement statut);
}