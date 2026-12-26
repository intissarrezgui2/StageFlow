package com.example.stageflowbackend.exception;

import org.springframework.http.HttpStatus;

// Erreur "métier" : un statut HTTP + un message lisible par le Frontend
public class ErreurApiException extends RuntimeException {

    private final HttpStatus statut;

    public ErreurApiException(HttpStatus statut, String message) {
        super(message);
        this.statut = statut;
    }

    public HttpStatus getStatut() {
        return statut;
    }

    public static ErreurApiException introuvable(String message) {
        return new ErreurApiException(HttpStatus.NOT_FOUND, message);          // 404
    }

    public static ErreurApiException conflit(String message) {
        return new ErreurApiException(HttpStatus.CONFLICT, message);           // 409
    }

    public static ErreurApiException requeteInvalide(String message) {
        return new ErreurApiException(HttpStatus.BAD_REQUEST, message);        // 400
    }

    public static ErreurApiException nonAuthentifie(String message) {
        return new ErreurApiException(HttpStatus.UNAUTHORIZED, message);       // 401
    }
}