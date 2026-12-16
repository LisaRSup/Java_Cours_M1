package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

// Mission(int id, String nom, Planete planetecible, Vaisseau vaisseau, List<Personnage> equipage)
// Les planètes, vaisseaux et personnages sont ceux des repositories SWAPI.
@Repository
public class MissionnRepositoryInMemory implements MissionRepository {

    private static List<Mission> missions = new ArrayList<>();

    @Override
    public void addMission(Mission mission){
        missions.add(mission);
    }

    @Override
    public List<Mission> findAll() {
        return missions;
    }

    @Override
    public Optional<Mission> findById(int id) {
        return missions.stream().filter(m -> m.id() == id).findFirst();
    }

    @Override
    public boolean vaisseauDejaUtilise(Vaisseau vaisseau) {
        return missions.stream().anyMatch(m ->
                m.vaisseau().id() == vaisseau.id()
        );
    }
}
