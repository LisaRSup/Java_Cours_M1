package com.supdevinci.rebelalliancemissionplanner.dto;

import java.util.List;

// Corps de requête pour créer une mission : on ne transmet que les identifiants
public record CreerMissionDTO(String nom, int planeteId, int vaisseauId, List<Integer> equipageIds) {
}
