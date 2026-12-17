package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.List;
import java.util.UUID;

public record MissionDTO(UUID id, String nom, Planete planetecible, Vaisseau vaisseau, List<Personnage> equipage) {
}