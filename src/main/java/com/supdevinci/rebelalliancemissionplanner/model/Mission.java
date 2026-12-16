package com.supdevinci.rebelalliancemissionplanner.model;

// Record d'une mission

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

public record Mission(int id, String nom, Planete planetecible, Vaisseau vaisseau, List<Personnage> equipage) {

    public Mission {
            if (nom == null || nom.isBlank()) {
                throw new IllegalArgumentException("Le nom du personnage " + id + " est obligatoire");
            }
    }

}