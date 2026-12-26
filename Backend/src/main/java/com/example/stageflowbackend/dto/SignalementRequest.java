package com.example.stageflowbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SignalementRequest(
        @NotNull(message = "L'offre est obligatoire")
        Long offreId,

        @NotBlank(message = "Le motif est obligatoire")
        @Size(max = 255, message = "Le motif ne doit pas dépasser 255 caractères")
        String motif
) {
}