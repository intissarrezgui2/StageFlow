package com.example.stageflowbackend.repository;

import com.example.stageflowbackend.Entités.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
}
