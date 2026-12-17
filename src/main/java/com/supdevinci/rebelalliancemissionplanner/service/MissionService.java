package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.CreerMissionDTO;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionRefuseeException;
import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaUtiliseException;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.model.*;
import com.supdevinci.rebelalliancemissionplanner.repository.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.supdevinci.rebelalliancemissionplanner.model.StatutEnum.*;


// Mission(UUID id, String nom, Planete planeteCible, Vaisseau vaisseau, List<Personnage> equipage)
@Service
public class MissionService {
    //Appel des Repositories
    private final PlaneteRepository planeteRepository;
    private final VaisseauRepository vaisseauRepository;
    private final PersonnageRepository personnageRepository;
    private final MissionRepository missionRepository;

    public MissionService(PlaneteRepository planeteRepository, VaisseauRepository vaisseauRepository,
                          PersonnageRepository personnageRepository, MissionRepository missionRepo) {
        this.planeteRepository = planeteRepository;
        this.vaisseauRepository = vaisseauRepository;
        this.personnageRepository = personnageRepository;
        this.missionRepository = missionRepo;
    }

    // Service pour créer des missions
    public MissionDTO creerMission(CreerMissionDTO creerMissionDTO) {
        int idPlanete = creerMissionDTO.planeteId();
        Planete planeteCible = planeteRepository.findById(idPlanete)
                .orElseThrow(() -> new MissionRefuseeException("Mission refusée, la planète est introuvable : " + idPlanete));

        int idVaisseau = creerMissionDTO.vaisseauId();
        Vaisseau vaisseau = vaisseauRepository.findById(idVaisseau)
                .orElseThrow(() -> new MissionRefuseeException("Mission refusée, le vaisseau est introuvable : " + idVaisseau));

        //rechercher si le vaisseau est déja utilisé
        if (missionRepository.vaisseauDejaUtilise(vaisseau)) {
            throw new VaisseauDejaUtiliseException("Mission refusée, le vaisseau est déjà utilisé pour une autre mission.");
        }

        // Pilote + passagers
        int tailleEquipe = vaisseau.capacitePassagers() + 1;
        List<Integer> equipageIds = creerMissionDTO.equipageIds();
        if (equipageIds == null || equipageIds.size() != tailleEquipe) {
            throw new MissionRefuseeException("Mission refusée, l'équipage doit contenir " + tailleEquipe + " personnage(s).");
        }

        List<Personnage> equipage = new ArrayList<>();
        for (Integer idPersonnage : equipageIds) {
            equipage.add(personnageRepository.findById(idPersonnage)
                    .orElseThrow(() -> new MissionRefuseeException("Personnage introuvable : " + idPersonnage)));
        }

        // R4 : l'équipage doit compter au moins un pilote du vaisseau
        boolean contientUnPilote = equipage.stream()
                .anyMatch(personnage -> vaisseau.estPilotablePar(personnage.id()));
        if (!contientUnPilote) {
            throw new MissionRefuseeException("Mission refusée, l'équipage doit compter au moins un pilote du vaisseau " + vaisseau.nom() + ".");
        }

        Mission mission = new Mission(UUID.randomUUID(), creerMissionDTO.nom(), planeteCible, vaisseau, equipage, PLANIFIEE);
        return MissionDTO.fromModel(missionRepository.addMission(mission));
    }

    public List<MissionDTO> findAll() {
        return missionRepository.findAll().stream().map(MissionDTO::fromModel).toList();
    }

    // Trouver une mission par id
    public MissionDTO findById(UUID id) {
        return missionRepository.findById(id)
                .map(MissionDTO::fromModel)
                .orElseThrow(() -> new RessourceIntrouvableException("Mission introuvable : " + id));
    }

    // Logique métier pour mettre à jour la statut
    public MissionDTO UpdateStatut(Mission mission) {
        switch (mission.getStatutEnum()) {
            case EN_COURS -> mission.setStatutEnum(TERMINEE);
            case PLANIFIEE -> mission.setStatutEnum(EN_COURS);
            case TERMINEE -> System.out.println("La mission est déjà terminée");
        }

        return MissionDTO.fromModel(mission);
    }
}
