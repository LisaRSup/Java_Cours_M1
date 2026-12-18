package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.StatutEnum;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

// Mission(UUID id, String nom, Planete planeteCible, Vaisseau vaisseau, List<Personnage> equipage)
// Les planètes, vaisseaux et personnages sont ceux des repositories SWAPI.
@Repository
@ConditionalOnProperty(name = "stockage.type", havingValue = "mémoire")
public class MissionRepositoryInMemory implements MissionRepository {

    private final List<Mission> missions = new ArrayList<>();


    @Override
    public Mission addMission(Mission mission){
        missions.add(mission);
        return mission;
    }

    @Override
    public Mission updateMission(Mission mission) {
        for (int i = 0; i < missions.size(); i++) {
            if (missions.get(i).getId().equals(mission.getId())) {
                missions.set(i, mission);
                return mission;
            }
        }
        throw new RessourceIntrouvableException("Mission introuvable : " + mission.getId());
    }

    @Override
    public List<Mission> findAll() {
        return missions;
    }

    @Override
    public Optional<Mission> findById(UUID id) {
        return missions.stream().filter(m -> m.getId().equals(id)).findFirst();
    }

    @Override
    public boolean vaisseauDejaUtilise(Vaisseau vaisseau) {
        return missions.stream().anyMatch(m ->
                m.getVaisseau().id() == vaisseau.id() && m.getStatutEnum() != StatutEnum.TERMINEE
        );
    }
}
