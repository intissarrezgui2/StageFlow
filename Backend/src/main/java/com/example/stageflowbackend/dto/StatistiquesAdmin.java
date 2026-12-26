package com.example.stageflowbackend.dto;

public record StatistiquesAdmin(
        long etudiants,
        long entreprises,
        long entreprisesEnAttente,
        long entreprisesVerifiees,
        long entreprisesRefusees,
        long offres,
        long offresEnAttente,
        long offresPubliees,
        long offresCloturees,
        long offresRefusees,
        long candidatures,
        long candidaturesEnAttente,
        long candidaturesAcceptees,
        long signalementsEnAttente
) {
}