package com.example.stageflowbackend.repository;

import com.example.stageflowbackend.Entités.Entreprise;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {
}
