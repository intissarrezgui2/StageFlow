package com.example.stageflowbackend.repository;

import com.example.stageflowbackend.Entités.OffreStage;
import com.example.stageflowbackend.enums.StatutOffre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface OffreStageRepository extends JpaRepository<OffreStage, Long> {

    boolean existsByEntrepriseId(Long entrepriseId);

    // Vrai si l'offre appartient bien à cette entreprise (contrôle de propriété)
    boolean existsByIdAndEntrepriseId(Long id, Long entrepriseId);

    // Toutes les offres d'une entreprise, tous statuts confondus
    List<OffreStage> findByEntrepriseId(Long entrepriseId);

    // Offres visibles publiquement : bon statut, date limite non dépassée, entreprise active
    @Query(value = """
            SELECT DISTINCT o FROM OffreStage o
            LEFT JOIN o.competencesRequises c
            WHERE o.statut = :statut
              AND o.entreprise.actif = true
              AND (o.dateLimite IS NULL OR o.dateLimite >= :aujourdhui)
              AND (:domaine IS NULL OR LOWER(o.domaine) LIKE LOWER(CONCAT('%', :domaine, '%')))
              AND (:localisation IS NULL OR LOWER(o.localisation) = LOWER(:localisation))
              AND (:competenceId IS NULL OR c.id = :competenceId)
            """,
            countQuery = """
            SELECT COUNT(DISTINCT o) FROM OffreStage o
            LEFT JOIN o.competencesRequises c
            WHERE o.statut = :statut
              AND o.entreprise.actif = true
              AND (o.dateLimite IS NULL OR o.dateLimite >= :aujourdhui)
              AND (:domaine IS NULL OR LOWER(o.domaine) LIKE LOWER(CONCAT('%', :domaine, '%')))
              AND (:localisation IS NULL OR LOWER(o.localisation) = LOWER(:localisation))
              AND (:competenceId IS NULL OR c.id = :competenceId)
            """)
    Page<OffreStage> rechercher(@Param("statut") StatutOffre statut,
                                @Param("aujourdhui") LocalDate aujourdhui,
                                @Param("domaine") String domaine,
                                @Param("localisation") String localisation,
                                @Param("competenceId") Long competenceId,
                                Pageable pageable);
}