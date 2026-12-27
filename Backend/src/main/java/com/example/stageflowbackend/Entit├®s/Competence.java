package com.example.stageflowbackend.Entités;

import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
@Entity
@Table(name = "competence")
@Getter
@Setter
@NoArgsConstructor
public class Competence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Le nom de la compétence est obligatoire")
    @Column(nullable = false, unique = true)
    private String nom;
}
