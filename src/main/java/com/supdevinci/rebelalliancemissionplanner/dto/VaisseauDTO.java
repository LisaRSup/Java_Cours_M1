package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.Set;

public record VaisseauDTO(int id, String nom, int capacitePassagers) {

    public static VaisseauDTO fromModel(Vaisseau vaisseau) {
        return new VaisseauDTO(vaisseau.id(), vaisseau.nom(), vaisseau.capacitePassagers());
    }

    public Vaisseau toModel() {
        return new Vaisseau(id, nom, capacitePassagers, Set.of());
    }
}
