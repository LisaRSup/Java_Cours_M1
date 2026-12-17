package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.CreerMissionDTO;
import com.supdevinci.rebelalliancemissionplanner.exception.LimiteMissionsEnCoursException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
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
    // L'Alliance a des ressources limitées
    private static final int MAX_MISSIONS_EN_COURS = 4;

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
        if (creerMissionDTO.nom() == null || creerMissionDTO.nom().isBlank()) {
            throw new MissionRefuseeException("Le nom de la mission est obligatoire");
        }

        int idPlanete = creerMissionDTO.planeteId();
        Planete planeteCible = planeteRepository.findById(idPlanete)
                .orElseThrow(() -> new RessourceIntrouvableException("Mission refusée, la planète est introuvable : " + idPlanete));

        int idVaisseau = creerMissionDTO.vaisseauId();
        Vaisseau vaisseau = vaisseauRepository.findById(idVaisseau)
                .orElseThrow(() -> new RessourceIntrouvableException("Mission refusée, le vaisseau est introuvable : " + idVaisseau));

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
                    .orElseThrow(() -> new RessourceIntrouvableException("Personnage introuvable : " + idPersonnage)));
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
    public MissionDTO updateStatut(Mission mission) {
        // Le statut actuel est celui enregistré, pas celui envoyé par le client
        Mission existante = missionRepository.findById(mission.getId())
                .orElseThrow(() -> new RessourceIntrouvableException("Mission introuvable : " + mission.getId()));

        switch (existante.getStatutEnum()) {
            case EN_COURS -> existante.setStatutEnum(TERMINEE);
            case PLANIFIEE -> {
                verifierLimiteMissionsEnCours();
                existante.setStatutEnum(EN_COURS);
            }
            // R5
            case TERMINEE -> throw new MissionDejaTermineeException("La mission est déjà terminée.");
        }

        return MissionDTO.fromModel(missionRepository.updateMission(existante));
    }

    private void verifierLimiteMissionsEnCours() {
        long missionsEnCours = missionRepository.findAll().stream()
                .filter(m -> m.getStatutEnum() == EN_COURS)
                .count();
        if (missionsEnCours >= MAX_MISSIONS_EN_COURS) {
            throw new LimiteMissionsEnCoursException("Mission refusée, " + MAX_MISSIONS_EN_COURS + " missions sont déjà en cours.");
        }
    }
}
