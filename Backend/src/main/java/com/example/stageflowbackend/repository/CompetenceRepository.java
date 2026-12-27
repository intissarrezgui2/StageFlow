package com.example.stageflowbackend.repository;

import com.example.stageflowbackend.Entités.Competence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompetenceRepository extends JpaRepository<Competence, Long> {

    boolean existsByNomIgnoreCase(String nom);
}