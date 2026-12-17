package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.CreerMissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/missions")
public class MissionController {

    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    @GetMapping
    public List<MissionDTO> getMissions() {
        return missionService.findAll();
    }

    @GetMapping("/{id}")
    public MissionDTO getMissionById(@PathVariable UUID id) {
        return missionService.findById(id);
    }

    @PostMapping
    public ResponseEntity<MissionDTO> creerMission(@Valid @RequestBody CreerMissionDTO dto) {
        MissionDTO mission = missionService.creerMission(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(mission);
    }
}
