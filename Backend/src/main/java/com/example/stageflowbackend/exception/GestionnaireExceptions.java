package com.example.stageflowbackend.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GestionnaireExceptions {

    private static Map<String, Object> corps(int status, String message) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("status", status);
        corps.put("message", message);
        return corps;
    }

    // Toujours du JSON, même si le client a demandé un autre type (ex. Accept: application/pdf)
    private static ResponseEntity<Map<String, Object>> reponse(HttpStatus statut, String message) {
        return ResponseEntity.status(statut)
                .contentType(MediaType.APPLICATION_JSON)
                .body(corps(statut.value(), message));
    }

    // Erreurs lancées par les controllers : 400, 401, 404, 409...
    @ExceptionHandler(ErreurApiException.class)
    public ResponseEntity<Map<String, Object>> erreurApi(ErreurApiException ex) {
        return reponse(ex.getStatut(), ex.getMessage());
    }

    // Validation (@Valid) : { status, message, errors: { champ: message } }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> donneesInvalides(MethodArgumentNotValidException ex) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> erreurs.putIfAbsent(e.getField(), e.getDefaultMessage()));
        Map<String, Object> corps = corps(400, "Données invalides");
        corps.put("errors", erreurs);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(corps);
    }

    // JSON absent, mal formé, ou valeur d'enum inconnue
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonIllisible() {
        return reponse(HttpStatus.BAD_REQUEST, "Corps de requête manquant ou JSON invalide");
    }

    // Paramètre d'URL de mauvais type (ex. une lettre à la place d'un id)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> parametreInvalide(MethodArgumentTypeMismatchException ex) {
        return reponse(HttpStatus.BAD_REQUEST, "Paramètre invalide : " + ex.getName());
    }

    // Fichier plus gros que la limite configurée
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> fichierTropVolumineux() {
        return ResponseEntity.status(413)
                .contentType(MediaType.APPLICATION_JSON)
                .body(corps(413, "Le fichier dépasse la taille maximale autorisée (5 Mo)."));
    }

    // Action refusée par une règle métier (ex. entreprise non vérifiée) : 403 avec message
    @ExceptionHandler(ActionInterditeException.class)
    public ResponseEntity<Map<String, Object>> actionInterdite(ActionInterditeException ex) {
        return reponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    // Filet de sécurité : la base refuse la donnée (doublon, contrainte) -> 409 au lieu d'un 500
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> conflitDonnees() {
        return reponse(HttpStatus.CONFLICT, "Opération impossible : cette donnée est en conflit avec une donnée existante");
    }
}