package com.example.stageflowbackend.controller;

import com.example.stageflowbackend.Entités.OffreStage;
import com.example.stageflowbackend.dto.SignalementRequest;
import com.example.stageflowbackend.dto.SignalementResponse;
import com.example.stageflowbackend.exception.ErreurApiException;
import com.example.stageflowbackend.service.SignalementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/signalements")
public class SignalementController {

    private final SignalementService signalementService;

    public SignalementController(SignalementService signalementService) {
        this.signalementService = signalementService;
    }

    // Un étudiant signale une offre publiée. L'auteur vient du jeton, jamais du body.
    @PostMapping
    public ResponseEntity<SignalementResponse> signaler(@AuthenticationPrincipal Jwt jwt,
                                                        @Valid @RequestBody SignalementRequest request) {
        Object uid = jwt.getClaim("uid");
        if (!(uid instanceof Number numero)) {
            throw ErreurApiException.nonAuthentifie("Jeton invalide");                                   // 401
        }
        long auteurId = numero.longValue();

        OffreStage offre = signalementService.offrePubliee(request.offreId())
                .orElseThrow(() -> ErreurApiException.introuvable("Offre introuvable ou non publiée"));  // 404
        if (signalementService.dejaSignale(auteurId, request.offreId())) {
            throw ErreurApiException.conflit("Vous avez déjà signalé cette offre");                      // 409
        }
        return ResponseEntity.ok(SignalementResponse.de(
                signalementService.creer(auteurId, offre, request.motif().trim())));
    }
}