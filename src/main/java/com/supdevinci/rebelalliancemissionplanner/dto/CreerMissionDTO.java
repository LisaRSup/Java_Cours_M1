package com.supdevinci.rebelalliancemissionplanner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

// Corps de requête pour créer une mission : on ne transmet que les identifiants
public record CreerMissionDTO(
        @NotBlank
        String nom,

        @NotNull
        @Positive
        Integer planeteId,

        @NotNull
        @Positive
        Integer vaisseauId,

        @NotEmpty
        List<@NotNull @Positive Integer> equipageIds) {
}
