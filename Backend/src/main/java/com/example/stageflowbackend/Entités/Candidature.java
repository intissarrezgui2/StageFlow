package com.example.stageflowbackend.Entités;

import com.example.stageflowbackend.enums.StatutCandidature;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(
        name = "candidature",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_etudiant_offre",
                        columnNames = {"etudiant_id", "offre_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateCandidature = LocalDate.now();

    @Enumerated(EnumType.STRING)
    private StatutCandidature statut = StatutCandidature.EN_ATTENTE;

    @ManyToOne(optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private OffreStage offre;

    public void annuler() {
        this.statut = StatutCandidature.ANNULEE;
    }

    public void accepter() {
        this.statut = StatutCandidature.ACCEPTEE;
    }

    public void refuser() {
        this.statut = StatutCandidature.REFUSEE;
    }
}
