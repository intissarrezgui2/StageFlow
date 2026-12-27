package com.example.stageflowbackend.Entités;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "administrateur")
@NoArgsConstructor
public class Administrateur extends Utilisateur {
}