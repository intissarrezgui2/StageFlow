package com.example.stageflowbackend.Entités;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "etudiant")
@Getter
@Setter
@NoArgsConstructor
public class Etudiant extends Utilisateur {

    private String formation;

    private String etablissement;

    private String niveau;

    private String ville;

    // Nom du fichier PDF stocké sur le serveur : géré uniquement par l'API, jamais envoyé par le client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String cvPath;

    @Pattern(regexp = "^(\\+216)?[0-9]{8}$",
            message = "Numéro de téléphone invalide (8 chiffres, préfixe +216 facultatif)")
    private String telephone;

    @JsonIgnore
    @OneToMany(mappedBy = "etudiant")
    private List<Candidature> candidatures = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "etudiant_competence",
            joinColumns = @JoinColumn(name = "etudiant_id"),
            inverseJoinColumns = @JoinColumn(name = "competence_id")
    )
    private Set<Competence> competences = new HashSet<>();
}