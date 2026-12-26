package com.example.stageflowbackend.Entités;

import com.example.stageflowbackend.enums.TypeStage;
import com.example.stageflowbackend.enums.StatutOffre;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonIgnore;


@Entity
@Table(name = "offre_stage")
@Getter
@Setter
@NoArgsConstructor
public class OffreStage {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Column(nullable = false)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String domaine;

    @Enumerated(EnumType.STRING)
    private TypeStage typeStage;

    @Positive(message = "La durée doit être positive")
    private Integer duree;

    private String localisation;

    private LocalDate dateLimite;

    @Enumerated(EnumType.STRING)
    private StatutOffre statut = StatutOffre.EN_ATTENTE;


    @ManyToOne(optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @JsonIgnore
    @OneToMany(mappedBy = "offre")
    private List<Candidature> candidatures = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "offre_competence",
            joinColumns = @JoinColumn(name = "offre_id"),
            inverseJoinColumns = @JoinColumn(name = "competence_id")
    )
    private Set<Competence> competencesRequises = new HashSet<>();


    public void cloturer() {
        this.statut = StatutOffre.CLOTUREE;
    }
}