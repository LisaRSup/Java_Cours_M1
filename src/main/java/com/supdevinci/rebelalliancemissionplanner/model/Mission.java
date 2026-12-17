package com.supdevinci.rebelalliancemissionplanner.model;

import java.util.List;
import java.util.UUID;

// Record d'une mission
public record Mission(UUID id, String nom, Planete planeteCible, Vaisseau vaisseau, List<Personnage> equipage) {

    public Mission {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la mission est obligatoire");
        }
        equipage = List.copyOf(equipage);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Mission n°" + id + " - " + nom + " : \n\n-" + planeteCible + "\n-" + vaisseau + "\n\nDétail de l'équipage : \n");
        for (Personnage membre: equipage){
            sb.append("- ").append(membre);
        }
        return sb.toString();
    }



}