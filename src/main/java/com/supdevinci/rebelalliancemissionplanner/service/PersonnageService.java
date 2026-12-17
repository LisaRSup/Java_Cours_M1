package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDTO;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PersonnageService {
    private final PersonnageRepository personnageRepository;

    public PersonnageService(PersonnageRepository personnageRepository) {
        this.personnageRepository = personnageRepository;
    }

    public List<PersonnageDTO> findAll() {
        return personnageRepository.findAll().stream().map(PersonnageDTO::fromModel).toList();
    }

    public PersonnageDTO findById(int id) {
        return personnageRepository.findById(id)
                .map(PersonnageDTO::fromModel)
                .orElseThrow(() -> new IllegalArgumentException("Personnage introuvable : " + id));
    }

}
