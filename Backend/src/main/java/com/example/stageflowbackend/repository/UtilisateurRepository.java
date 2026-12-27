package com.example.stageflowbackend.repository;

import com.example.stageflowbackend.Entités.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    // Mise à jour directe du mot de passe (sert à hacher les anciens mots de passe en clair,
    // sans passer par la validation des entités)
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = "UPDATE utilisateur SET mot_de_passe = :hash WHERE id = :id", nativeQuery = true)
    int mettreAJourMotDePasse(@Param("id") Long id, @Param("hash") String hash);
}