package com.example.stageflowbackend.dto;

import com.example.stageflowbackend.Entités.Signalement;
import com.example.stageflowbackend.enums.StatutSignalement;

import java.time.LocalDate;

public record SignalementResponse(
        Long id,
        String motif,
        LocalDate dateSignalement,
        StatutSignalement statut,
        Long auteurId,
        Long offreId,
        String offreTitre
) {
    public static SignalementResponse de(Signalement s) {
        return new SignalementResponse(s.getId(), s.getMotif(), s.getDateSignalement(), s.getStatut(),
                s.getAuteur().getId(), s.getOffre().getId(), s.getOffre().getTitre());
    }
}