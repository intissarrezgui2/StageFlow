package com.example.stageflowbackend.dto;


public record AuthResponse(String token, String type, long expiresIn, ProfilConnecte utilisateur) {
}