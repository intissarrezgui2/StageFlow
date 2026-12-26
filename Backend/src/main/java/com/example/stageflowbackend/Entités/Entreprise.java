package com.example.stageflowbackend.Entités;

import com.example.stageflowbackend.enums.StatutVerification;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "entreprise")
@Getter
@Setter
@NoArgsConstructor
public class Entreprise extends Utilisateur {

    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    private String nomEntreprise;

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
    private String description;

    private String secteur;

    private String localisation;

    @Pattern(regexp = "^https?://\\S+$",
            message = "Site web invalide (doit commencer par http:// ou https://)")
    private String siteWeb;

    @Enumerated(EnumType.STRING)
    private StatutVerification statut = StatutVerification.EN_ATTENTE;

    @JsonIgnore
    @OneToMany(mappedBy = "entreprise")
    private List<OffreStage> offres = new ArrayList<>();
}