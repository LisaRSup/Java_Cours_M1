package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;
import java.util.UUID;

public record MissionDTO(UUID id, String nom, PlaneteDTO planetecible, VaisseauDTO vaisseau, List<PersonnageDTO> equipage) {

    public static MissionDTO fromModel(Mission mission) {
        return new MissionDTO(
                mission.id(),
                mission.nom(),
                PlaneteDTO.fromModel(mission.planetecible()),
                VaisseauDTO.fromModel(mission.vaisseau()),
                mission.equipage().stream().map(PersonnageDTO::fromModel).toList()
        );
    }
}
