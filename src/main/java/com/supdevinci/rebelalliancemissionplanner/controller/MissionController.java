package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.CreerMissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionRefuseeException;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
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
    public ResponseEntity<MissionDTO> creerMission(@Valid @RequestBody CreerMissionDTO dto) {
        if (dto.nom() == null || dto.nom().isBlank()) {
            throw new MissionRefuseeException("Le nom de la mission est obligatoire");
        }

        MissionDTO mission = missionService.creerMission(dto);
        LOG.info("La mission {} a été créé", mission.nom());
        return ResponseEntity.created(URI.create("/api/missions/" + mission.id())).body(mission);
    }

    @PatchMapping("/{id}")
    public MissionDTO updateStatut(@PathVariable UUID id) {
        MissionDTO mission = missionService.updateStatut(id);
        LOG.info("La mission {} est passée au statut {}", id, mission.statutEnum());
        return mission;
    }
}
