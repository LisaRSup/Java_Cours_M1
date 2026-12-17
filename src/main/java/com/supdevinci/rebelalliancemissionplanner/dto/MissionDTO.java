package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.StatutEnum;

import java.util.List;
import java.util.UUID;

public record MissionDTO(UUID id, String nom, PlaneteDTO planeteCible, VaisseauDTO vaisseau, List<PersonnageDTO> equipage, StatutEnum statutEnum) {

    public static MissionDTO fromModel(Mission mission) {
        return new MissionDTO(
                mission.getId(),
                mission.getNom(),
                PlaneteDTO.fromModel(mission.getPlaneteCible()),
                VaisseauDTO.fromModel(mission.getVaisseau()),
                mission.getEquipage().stream().map(PersonnageDTO::fromModel).toList(),
                mission.getStatutEnum()
        );
    }

    public Mission toModel() {
        return new Mission(
                id,
                nom,
                planeteCible.toModel(),
                vaisseau.toModel(),
                equipage.stream().map(PersonnageDTO::toModel).toList(),
                statutEnum
        );
    }
}
