package com.example.stageflowbackend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CompetenceIdsRequest {

    @NotNull(message = "La liste des compétences est obligatoire")
    private List<Long> competenceIds;
}