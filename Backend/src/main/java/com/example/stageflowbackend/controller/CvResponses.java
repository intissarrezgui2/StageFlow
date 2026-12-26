package com.example.stageflowbackend.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

public final class CvResponses {

    private CvResponses() {
    }

    // Réponse standard pour l'affichage d'un CV PDF
    public static ResponseEntity<Resource> pdf(Resource cv) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"cv.pdf\"")
                .header("X-Content-Type-Options", "nosniff")
                .body(cv);
    }
}