package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

// Mission(UUID id, String nom, Planete planetecible, Vaisseau vaisseau, List<Personnage> equipage)
// Les planètes, vaisseaux et personnages sont ceux des repositories SWAPI.
@Repository
public class MissionnRepositoryInMemory implements MissionRepository {

    private static List<Mission> missions = new ArrayList<>();


    @Override
    public Mission addMission(Mission mission){
        missions.add(mission);
        return mission;
    }

    @Override
    public List<Mission> findAll() {
        return missions;
    }

    @Override
    public Optional<Mission> findById(UUID id) {
        return missions.stream().filter(m -> m.id().equals(id)).findFirst();
    }

    @Override
    public boolean vaisseauDejaUtilise(Vaisseau vaisseau) {
        return missions.stream().anyMatch(m ->
                m.vaisseau().id() == vaisseau.id()
        );
    }
}
