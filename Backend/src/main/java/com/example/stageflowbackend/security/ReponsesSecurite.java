package com.example.stageflowbackend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

// 401 et 403 produits par la sécurité (avant les controllers), en JSON { status, message }
@Component
public class ReponsesSecurite implements AuthenticationEntryPoint, AccessDeniedHandler {

    // 401 : pas de jeton, jeton invalide, expiré ou compte désactivé
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        response.setHeader("WWW-Authenticate", "Bearer");
        ecrire(response, 401, "Authentification requise : jeton absent, invalide ou expiré");
    }

    // 403 : connecté, mais pas le droit
    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        ecrire(response, 403, "Accès refusé : vous n'avez pas le droit d'effectuer cette action");
    }

    private static void ecrire(HttpServletResponse response, int statut, String message) throws IOException {
        response.setStatus(statut);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":" + statut + ",\"message\":\"" + message + "\"}");
    }
}