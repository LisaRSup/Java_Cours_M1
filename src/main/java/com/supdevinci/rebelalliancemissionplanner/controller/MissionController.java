package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.CreerMissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/missions")
public class MissionController {

    private static final Logger LOG = LoggerFactory.getLogger(MissionController.class);

    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    @GetMapping
    public List<MissionDTO> getMissions() {
        List<MissionDTO> missions = missionService.findAll();
        LOG.info("{} missions trouvées", missions.size());
        return missions;
    }

    @GetMapping("/{id}")
    public MissionDTO getMissionById(@PathVariable UUID id) {
        LOG.info("la mission avec l'id {} a été trouvé", missionService.findById(id));
        return missionService.findById(id);
    }

    @PostMapping
    public ResponseEntity<MissionDTO> creerMission(@RequestBody CreerMissionDTO dto) {
        MissionDTO mission = missionService.creerMission(dto);
        LOG.info("La mission {} a été créé", mission.nom());
        return ResponseEntity.status(HttpStatus.CREATED).body(mission);
    }

    @PutMapping
    public ResponseEntity<MissionDTO> updateStatut(@RequestBody Mission dto) {
        MissionDTO mission = missionService.UpdateStatut(dto);
        LOG.info("Le statut de la mission a été mis à jour", mission.statutEnum);
        return  ResponseEntity.status(HttpStatus.OK).body(mission);

    }
}
