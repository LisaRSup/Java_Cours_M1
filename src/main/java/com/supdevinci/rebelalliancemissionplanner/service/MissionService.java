package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.CreerMissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


// Mission(UUID id, String nom, Planete planetecible, Vaisseau vaisseau, List<Personnage> equipage)
@Service
public class MissionService {
    //Appel des Repositories
    private final PlaneteRepository planeterepo;
    private final VaisseauRepository vaisseaurepo;
    private final PersonnageRepository personnagerepo;
    private final MissionRepository missionRepo;

    public MissionService(PlaneteRepository planeterepo, VaisseauRepository vaisseaurepo,
                          PersonnageRepository personnagerepo, MissionRepository missionRepo) {
        this.planeterepo = planeterepo;
        this.vaisseaurepo = vaisseaurepo;
        this.personnagerepo = personnagerepo;
        this.missionRepo = missionRepo;
    }

    // Service pour créer des missions
    public MissionDTO creerMission(CreerMissionDTO creerMissionDTO) {
        int idPlanete = creerMissionDTO.planeteId();
        Planete planetecible = planeterepo.findById(idPlanete)
                .orElseThrow(() -> new IllegalArgumentException("Mission refusée, la planète est introuvable : " + idPlanete));

        int idVaisseau = creerMissionDTO.vaisseauId();
        Vaisseau vaisseau = vaisseaurepo.findById(idVaisseau)
                .orElseThrow(() -> new IllegalArgumentException("Mission refusée, le vaisseau est introuvable : " + idVaisseau));

        //rechercher si le vaisseau est déja utilisé
        if (missionRepo.vaisseauDejaUtilise(vaisseau)) {
            throw new IllegalArgumentException("Mission refusée, le vaisseau est déjà utilisé pour une autre mission.");
        }

        // Pilote + passagers
        int tailleEquipe = vaisseau.capacitePassagers() + 1;
        List<Integer> equipageIds = creerMissionDTO.equipageIds();
        if (equipageIds == null || equipageIds.size() != tailleEquipe) {
            throw new IllegalArgumentException("Mission refusée, l'équipage doit contenir " + tailleEquipe + " personnage(s).");
        }

        List<Personnage> equipage = new ArrayList<>();
        for (Integer idPersonnage : equipageIds) {
            equipage.add(personnagerepo.findById(idPersonnage)
                    .orElseThrow(() -> new IllegalArgumentException("Personnage introuvable : " + idPersonnage)));
        }

        Mission mission = new Mission(UUID.randomUUID(), creerMissionDTO.nom(), planetecible, vaisseau, equipage);
        return MissionDTO.fromModel(missionRepo.addMission(mission));
    }

    public List<MissionDTO> findAll() {
        return missionRepo.findAll().stream().map(MissionDTO::fromModel).toList();
    }

    // Trouver une mission par id
    public MissionDTO findById(UUID id) {
        return missionRepo.findById(id)
                .map(MissionDTO::fromModel)
                .orElseThrow(() -> new IllegalArgumentException("Mission introuvable : " + id));
    }
}
