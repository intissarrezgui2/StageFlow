package com.example.stageflowbackend.Entités;

import com.example.stageflowbackend.enums.StatutSignalement;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "signalement")
@Getter
@Setter
@NoArgsConstructor
public class Signalement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String motif;

    private LocalDate dateSignalement = LocalDate.now();

    @Enumerated(EnumType.STRING)
    private StatutSignalement statut = StatutSignalement.EN_ATTENTE;

    @ManyToOne(optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur auteur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private OffreStage offre;

    public void traiter() {
        this.statut = StatutSignalement.TRAITE;
    }

    public void rejeter() {
        this.statut = StatutSignalement.REJETE;
    }
}