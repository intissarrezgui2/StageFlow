package com.example.stageflowbackend.repository;

import com.example.stageflowbackend.Entités.Candidature;
import com.example.stageflowbackend.Entités.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByOffreId(Long offreId);

    boolean existsByEtudiantIdAndOffreId(Long etudiantId, Long offreId);

    List<Candidature> findByEtudiantId(Long etudiantId);

    List<Candidature> findByOffreId(Long offreId);

    // Vrai si la candidature appartient à cet étudiant
    boolean existsByIdAndEtudiantId(Long id, Long etudiantId);

    // Vrai si la candidature concerne une offre de cette entreprise
    boolean existsByIdAndOffreEntrepriseId(Long id, Long entrepriseId);

    // Vrai si l'étudiant a postulé à au moins une offre de cette entreprise
    boolean existsByEtudiantIdAndOffreEntrepriseId(Long etudiantId, Long entrepriseId);

    // Étudiants (sans doublon) qui ont postulé aux offres de cette entreprise
    @Query("SELECT DISTINCT c.etudiant FROM Candidature c WHERE c.offre.entreprise.id = :entrepriseId")
    List<Etudiant> findEtudiantsByEntrepriseId(@Param("entrepriseId") Long entrepriseId);
}