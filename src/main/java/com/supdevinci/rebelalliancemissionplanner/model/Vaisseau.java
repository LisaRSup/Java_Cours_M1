package com.supdevinci.rebelalliancemissionplanner.model;

// Fourni par le starter. Les noms (classes, attributs, méthodes, packages) ne sont pas imposés :
// renommez, déplacez, complétez ce dont vous avez besoin.
import java.util.Set;

// capacitePassagers = places hors pilote : un équipage compte au plus capacitePassagers + 1 personnes.
// piloteIds = ids des personnages capables de piloter ce vaisseau (R4).
public record Vaisseau(int id, String nom, int capacitePassagers, Set<Integer> piloteIds) {

    public Vaisseau {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du vaisseau " + id + " est obligatoire");
        }
        if (capacitePassagers < 0) {
            throw new IllegalArgumentException("Capacité négative pour le vaisseau " + nom + " : " + capacitePassagers);
        }
        // Copie immuable, jamais null
        piloteIds = (piloteIds == null) ? Set.of() : Set.copyOf(piloteIds);
    }

    // Vrai si le personnage fait partie des pilotes de ce vaisseau
    public boolean estPilotablePar(int personnageId) {
        return piloteIds.contains(personnageId);
    }

    @Override
    public String toString() {
        return "Vaisseau n°" + id + " - " + nom + " - " + capacitePassagers + " passagers max (hors pilote)";
    }
}
