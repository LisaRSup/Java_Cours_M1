package com.supdevinci.rebelalliancemissionplanner.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

// Fourni par le starter. Les noms (classes, attributs, méthodes, packages) ne sont pas imposés :
// renommez, déplacez, complétez ce dont vous avez besoin.
public interface MissionRepository {

    List<Mission> findAll();

    Optional<Mission> findById(UUID id);

    Mission addMission(Mission mission);

    Mission updateMission(Mission mission);

    boolean vaisseauDejaUtilise(Vaisseau vaisseau);
}