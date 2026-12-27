package com.example.stageflowbackend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CandidatureRequest {

    @NotNull(message = "L'id de l'étudiant est obligatoire")
    private Long etudiantId;

    @NotNull(message = "L'id de l'offre est obligatoire")
    private Long offreId;
}
